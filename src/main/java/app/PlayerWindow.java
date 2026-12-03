package app;

import java.util.Optional;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import musicLib.Track;
import musicLib.localSongs;
import musicPlayer.Player;

/**
 * The player window: a pill shaped MP3 player with a terminal style screen.
 *
 * Layout, left to right: prev/play/next with the library "L" button under them,
 * the screen with the song name, the album cover and the exit button.
 *
 * All the looks live in resources/app/player.css. This file only builds the
 * nodes, gives them style classes and passes clicks to @see Player.
 */
public class PlayerWindow {
  private static final String CSS_URL = PlayerWindow.class.getResource("/app/player.css").toExternalForm();
  // magic number for the size, play around with it. see what happenes.
  private static final double ART_SIZE = 78;

  // Matches the :playing CSS state when a track is actively playing
  // check out the css graphics from oracle.
  // Works as changing us, like hover features.
  private static final PseudoClass PLAYING = PseudoClass.getPseudoClass("playing");

  private final Player player;
  private final localSongs local;
  private final Stage stage;

  // Things refresh() updates.
  private final Label prompt = new Label();
  private final Label title = new Label("No song");
  private final ImageView cover = new ImageView();
  private final Label coverPlaceholder = new Label(":D");
  private Button playBtn;
  private LibraryWindow library;

  public PlayerWindow(Player player, localSongs local, Stage stage) {
    this.player = player;
    this.local = local;
    this.stage = stage;
  }

  public void show() {
    // Playback buttons. Each one gets its own icon Region, the shape comes from
    // CSS.
    Button prevBtn = roundButton("prev-btn");
    playBtn = roundButton("play-btn");
    Button nextBtn = roundButton("next-btn");

    // just swing actions but with javafx now.
    prevBtn.setOnAction(e -> {
      player.previous();
      refresh();
    });

    playBtn.setOnAction(e -> {
      player.togglePlay();
      refresh();
    });

    nextBtn.setOnAction(e -> {
      player.next();
      refresh();
    });

    /**
     * Below creates the proper buttons using JavaFX.
     * 
     * @see FxHelper @see LibraryWindow
     */
    HBox controls = new HBox(prevBtn, playBtn, nextBtn);
    controls.getStyleClass().add("controls");

    // making the Lib button object.
    library = new LibraryWindow(player, local, stage, CSS_URL, this::refresh);
    Button libBtn = roundButton("lib-btn");
    libBtn.setOnAction(e -> library.toggle());

    // The left "pod": controls on top, L underneath.
    VBox pod = new VBox(controls, libBtn);
    pod.getStyleClass().add("pod");

    StackPane screen = buildScreen();
    HBox.setHgrow(screen, Priority.ALWAYS); // takes whatever width is left over

    StackPane artFrame = buildArtFrame();

    // Exit at the right end of the pill, like the cap on the end of the stick.
    Button exitBtn = roundButton("exit-btn");
    exitBtn.setOnAction(e -> quit());

    // The pill.
    HBox body = new HBox(pod, screen, artFrame, exitBtn);
    body.getStyleClass().add("body");

    StackPane root = new StackPane(body);
    root.getStyleClass().add("root-pane");

    Scene scene = new Scene(root, 700, 170);
    scene.setFill(Color.TRANSPARENT); // no white rectangle behind the pill
    scene.getStylesheets().add(CSS_URL);

    FxHelper.makeDraggable(stage, scene);

    stage.initStyle(StageStyle.TRANSPARENT); // must be before show()
    stage.setTitle("Chunky Pod"); // still shows in the taskbar
    stage.setScene(scene);
    stage.show();

    refresh();
  }

  // The screen: a dark rim (.screen) holding the glass (.glass). The glass stacks
  // the terminal text and a scanline overlay on top of each other.
  private StackPane buildScreen() {
    // Top line, dimmed like a shell prompt. Text is set in refresh().
    prompt.getStyleClass().add("term-dim");

    // Should be a blinking cursor, issue for later.
    title.getStyleClass().add("term-text");
    Label cursor = new Label(" ");
    cursor.getStyleClass().addAll("term-text", "cursor");
    HBox titleLine = new HBox(title, cursor);
    titleLine.getStyleClass().add("term-line");

    VBox terminal = new VBox(prompt, titleLine);
    terminal.getStyleClass().add("terminal");

    // Horizontal lines over the text, like an old CRT.
    // checkout dev edwin old crt javafx + css to see how it interacts.
    Region scanlines = new Region();
    scanlines.getStyleClass().add("scanlines");
    scanlines.setMouseTransparent(true);

    StackPane glass = new StackPane(terminal, scanlines);
    glass.getStyleClass().add("glass");

    StackPane screen = new StackPane(glass);
    screen.getStyleClass().add("screen");

    return screen;
  }

  // The album cover in a frame that matches the screen. The note shows when there
  // is no cover.
  private StackPane buildArtFrame() {
    coverPlaceholder.getStyleClass().add("art-placeholder");

    cover.getStyleClass().add("art");
    cover.setFitWidth(ART_SIZE);
    cover.setFitHeight(ART_SIZE);
    cover.setSmooth(true);
    FxHelper.clipRounded(cover);

    StackPane frame = new StackPane(coverPlaceholder, cover);
    frame.getStyleClass().add("art-frame");
    return frame;
  }

  private void refresh() {
    Optional<Track> current = player.current();

    title.setText(current.map(Track::toString).orElse("No song"));
    if (current.isEmpty()) {
      prompt.setText("~/ChunkyMP3 $ open a folder with L");
    } else {
      prompt.setText(player.isPlaying() ? "~/ChunkyMP3 $ play" : "~/ChunkyMP3$ pause");
    }

    // Triangle when paused, bars when playing.
    playBtn.pseudoClassStateChanged(PLAYING, player.isPlaying());

    library.highlightCurrent();

    // Show the current song's album art, or the note if it has none.
    showCover(current.map(Track::getCover).orElse(null));
  }

  private void showCover(Image img) {
    if (img == null) {
      cover.setImage(null); // clear the previous song's art
      coverPlaceholder.setVisible(true);
      return;
    }
    cover.setViewport(FxHelper.squareViewport(img));
    cover.setImage(img);
    coverPlaceholder.setVisible(false);
  }

  // Stop the song before closing, so the MediaPlayer doesn't keep the app alive.
  private void quit() {
    player.current().ifPresent(Track::stop);
    Platform.exit();
  }

  // class to round every css class.
  private Button roundButton(String styleClass) {
    Region icon = new Region();
    icon.getStyleClass().add("icon");

    Button b = new Button("");
    b.getStyleClass().addAll("round-btn", styleClass);
    b.setGraphic(icon);
    return b;
  }
}
