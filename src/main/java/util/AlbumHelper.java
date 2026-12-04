package util;

import java.io.File;
import com.mpatric.mp3agic.Mp3File;
import java.io.ByteArrayInputStream;
import javafx.scene.image.Image;

public final class AlbumHelper {

  // The cover stored inside the MP3, as a JavaFX Image. null if there is none.
  public static Image readCover(File file) {
    try {
      Mp3File mp3 = new Mp3File(file.getAbsolutePath());

      // hasID3v1 tags are only white pngs. NOT READ
      if (mp3.hasId3v2Tag()) {
        byte[] bytes = mp3.getId3v2Tag().getAlbumImage();
        if (bytes != null) {
          Image img = new Image(new ByteArrayInputStream(bytes));
          // Broken image data doesn't throw, it just sets isError().
          return img.isError() ? null : img;
        }
      }
    } catch (Exception e) {
      System.err.println("Unable to read album cover" + file.getName() + ". " + e);
    }
    return null;
  }

  public static String getArtist(File file) {
    try {
      Mp3File mp3 = new Mp3File(file.getAbsolutePath());

      if (mp3.hasId3v2Tag()) {
        String artist = mp3.getId3v2Tag().getArtist();

        if (artist != null && !artist.isBlank()) {
          return artist;
        }
      }

      if (mp3.hasId3v1Tag()) {
        String artist = mp3.getId3v1Tag().getArtist();

        if (artist != null && !artist.isBlank()) {
          return artist;
        }
      }

    } catch (Exception e) {
      System.err.println("Unable to read artist metadata: "
          + e.getMessage());
    }

    return "Unknown Artist";
  }
}
