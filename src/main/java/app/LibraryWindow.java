package app;

import java.io.File;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import musicLib.Track;
import musicLib.localSongs;
import musicPlayer.Player;

/**
 * The library: a small window under the pill with "Open Folder" and the song
 * list.
 *
 * @see PlayerWindow creates it and the "L" button calls @see #toggle().
 *      When the library changes what is playing (new folder, double click on a
 *      song)
 *      it calls onChange so the pill can update its screen, buttons and cover.
 */
public class LibraryWindow {
  // Same vars from the regular swing gui. difference is ObservableList<Track>
  private final Player player;
  private final localSongs local;
  private final Stage owner; // the pill window
  private final Runnable onChange;

  private final ObservableList<Track> songRows = FXCollections.observableArrayList();
  private final ListView<Track> songList = new ListView<>(songRows);
  private final Stage stage;

  public LibraryWindow(Player player, localSongs local, Stage owner, String cssUrl, Runnable onChange) {
    this.player = player;
    this.local = local;
    this.owner = owner;
    this.onChange = onChange;

    Button openButton = new Button("Open Folder");
    openButton.getStyleClass().add("library-btn");
    openButton.setFocusTraversable(false);
    openButton.setOnAction(e -> openFolder());

    songList.getStyleClass().add("song-list");
    // Double click a song to play it.
    songList.setOnMouseClicked(e -> {
      if (e.getClickCount() == 2) {
        player.playAt(songList.getSelectionModel().getSelectedIndex());
        onChange.run();
      }
    });

    VBox box = new VBox(openButton, songList);
    box.getStyleClass().add("library");
    VBox.setVgrow(songList, Priority.ALWAYS); // the list takes the rest of the height

    Scene scene = new Scene(box, 320, 260);
    scene.setFill(Color.TRANSPARENT); // no white corners around the rounded box
    scene.getStylesheets().add(cssUrl);

    stage = new Stage(StageStyle.TRANSPARENT);
    stage.initOwner(owner); // closes with the player and stays above it
    stage.setScene(scene);

    // Keep it attached under the pill while the pill is dragged around.
    owner.xProperty().addListener((obs, oldX, newX) -> place());
    owner.yProperty().addListener((obs, oldY, newY) -> place());
  }

  // The "L" button.
  public void toggle() {
    if (stage.isShowing()) {
      stage.hide();
    } else {
      place();
      stage.show();
    }
  }

  // highlight the current song.
  public void highlightCurrent() {
    int i = player.current().map(t -> player.getQueue().indexOf(t)).orElse(-1);
    if (i >= 0) {
      songList.getSelectionModel().select(i);
      songList.scrollTo(i);
    } else {
      songList.getSelectionModel().clearSelection();
    }
  }

  // padding for our object
  private void place() {
    stage.setX(owner.getX() + 40);
    stage.setY(owner.getY() + owner.getHeight() - 10);
  }

  // removed the old swing file opener, refactored.
  private void openFolder() {
    DirectoryChooser chooser = new DirectoryChooser();
    chooser.setTitle("Pick a music folder");
    File folder = chooser.showDialog(stage);
    if (folder == null) {
      return; // user pressed cancel
    }

    int count = local.loadFolder(folder);
    if (count == 0) {
      Alert alert = new Alert(Alert.AlertType.INFORMATION,
          "No MP3 files found in " + folder.getName());
      alert.initOwner(owner);
      alert.showAndWait();
    }

    player.onSourcesChanged();

    // queueu
    songRows.setAll(player.getQueue());
    onChange.run();
  }
}
