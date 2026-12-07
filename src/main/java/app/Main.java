package app;

import javafx.application.Application;
import javafx.stage.Stage;
import musicLib.Library;
import musicLib.localSongs;
import musicPlayer.Player;

/**
 * Starts the app and builds the window.
 *
 * <p>Main only builds the buttons and passes clicks to @see Player. To see how the display is being
 * shown take a look at @see PlayerWindow. It never plays songs itself, the Player decides what
 * plays.
 */
public class Main extends Application {
  public static void main(String[] args) {
    // Starts JavaFX, which then calls start() on the JavaFX thread.
    launch(args);
  }

  @Override
  public void start(Stage stage) {
    Library musLib = new Library();
    localSongs local = new localSongs();
    Player player = new Player(musLib);

    musLib.addSource(local);
    new PlayerWindow(player, local, stage).show();
  }
}
