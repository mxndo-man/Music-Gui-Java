package app;

import javafx.geometry.Bounds;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

/** Small JavaFX helpers that work for any window. */
public final class FxHelper {

  private FxHelper() {}

  // Rounds
  public static void clipRounded(Node node) {
    double arc = 10;

    Rectangle frame = new Rectangle();

    frame.setArcWidth(arc);
    frame.setArcHeight(arc);

    // Match the node's size now and every time it changes.
    // changes as it moves, will always be rounded no matter what.
    sizeClip(frame, node.getLayoutBounds());

    node.layoutBoundsProperty()
        .addListener((obserable, oldBounds, newBounds) -> sizeClip(frame, newBounds));

    node.setClip(frame);
  }

  private static void sizeClip(Rectangle frame, Bounds b) {
    frame.setWidth(b.getWidth());
    frame.setHeight(b.getHeight());
  }

  /**
   * This will help shrink the album cover and make sure its the correct size.
   *
   * @see clipRounded Shrink it to by making each side 1080-420 and then shrink it to our 78px x
   *     78px,
   * @see PlayerWindow,set.fitWidth, set.fitHeight
   */
  public static Rectangle2D squareViewport(Image img) {
    double side = Math.min(img.getWidth(), img.getHeight());
    return new Rectangle2D((img.getWidth() - side) / 2, (img.getHeight() - side) / 2, side, side);
  }

  // Should be in the display/show of our window.
  // only makeDraggable can use it.
  private static final class Delta {
    double x, y;
  }

  /**
   * Using delta values to get exact cords of where the GUI resides.
   *
   * <p>Should a user make the library draggable too?
   */
  public static void makeDraggable(Stage stage, Scene scene) {
    final Delta dragDelta = new Delta();

    scene.addEventFilter(
        MouseEvent.MOUSE_PRESSED,
        event -> {
          if (event.isPrimaryButtonDown()) {
            dragDelta.x = event.getSceneX();
            dragDelta.y = event.getSceneY();
          }
        });
    scene.addEventFilter(
        MouseEvent.MOUSE_DRAGGED,
        event -> {
          if (event.isPrimaryButtonDown()) {
            stage.setX(event.getScreenX() - dragDelta.x);
            stage.setY(event.getScreenY() - dragDelta.y);
          }
        });
  }
}
