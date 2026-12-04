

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
 * The player window: a pill shaped MP3 player
 * with a terminal style screen.
 */
public class PlayerWindow {

  private static final String CSS_URL =
      PlayerWindow.class.getResource("/app/player.css").toExternalForm();

  private static final double ART_SIZE = 78;

  private static final PseudoClass PLAYING =
      PseudoClass.getPseudoClass("playing");

  private final Player player;
  private final localSongs local;
  private final Stage stage;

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

    Button prevBtn = roundButton("prev-btn");
    playBtn = roundButton("play-btn");
    Button nextBtn = roundButton("next-btn");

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

    HBox controls = new HBox(prevBtn, playBtn, nextBtn);
    controls.getStyleClass().add("controls");

    library = new LibraryWindow(
        player, local, stage, CSS_URL, this::refresh);

    Button libBtn = roundButton("lib-btn");
    libBtn.setOnAction(e -> library.toggle());

    VBox pod = new VBox(controls, libBtn);
    pod.getStyleClass().add("pod");

    StackPane screen = buildScreen();
    HBox.setHgrow(screen, Priority.ALWAYS);

    StackPane artFrame = buildArtFrame();

    Button exitBtn = roundButton("exit-btn");
    exitBtn.setOnAction(e -> quit());

    HBox body = new HBox(pod, screen, artFrame, exitBtn);
    body.getStyleClass().add("body");

    StackPane root = new StackPane(body);
    root.getStyleClass().add("root-pane");

    Scene scene = new Scene(root, 700, 170);
    scene.setFill(Color.TRANSPARENT);
    scene.getStylesheets().add(CSS_URL);

    FxHelper.makeDraggable(stage, scene);

    stage.initStyle(StageStyle.TRANSPARENT);
    stage.setTitle("Chunky Pod");
    stage.setScene(scene);

    // Automatically refresh the JavaFX interface
    // when the next song starts.
    player.setOnChange(() ->
        Platform.runLater(this::refresh));

    stage.show();

    refresh();
  }

  private StackPane buildScreen() {

    prompt.getStyleClass().add("term-dim");

    title.getStyleClass().add("term-text");

    Label cursor = new Label(" ");
    cursor.getStyleClass().addAll("term-text", "cursor");

    HBox titleLine = new HBox(title, cursor);
    titleLine.getStyleClass().add("term-line");

    VBox terminal = new VBox(prompt, titleLine);
    terminal.getStyleClass().add("terminal");

    Region scanlines = new Region();
    scanlines.getStyleClass().add("scanlines");
    scanlines.setMouseTransparent(true);

    StackPane glass = new StackPane(terminal, scanlines);
    glass.getStyleClass().add("glass");

    StackPane screen = new StackPane(glass);
    screen.getStyleClass().add("screen");

    return screen;
  }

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
      prompt.setText(player.isPlaying()
          ? "~/ChunkyMP3 $ play"
          : "~/ChunkyMP3$ pause");
    }

    playBtn.pseudoClassStateChanged(PLAYING, player.isPlaying());

    library.highlightCurrent();

    showCover(current.map(Track::getCover).orElse(null));
  }

  private void showCover(Image img) {

    if (img == null) {
      cover.setImage(null);
      coverPlaceholder.setVisible(true);
      return;
    }

    cover.setViewport(FxHelper.squareViewport(img));
    cover.setImage(img);
    coverPlaceholder.setVisible(false);
  }

  private void quit() {
    player.current().ifPresent(Track::stop);
    Platform.exit();
  }

  private Button roundButton(String styleClass) {

    Region icon = new Region();
    icon.getStyleClass().add("icon");

    Button b = new Button("");
    b.getStyleClass().addAll("round-btn", styleClass);
    b.setGraphic(icon);

    return b;
  }
}
