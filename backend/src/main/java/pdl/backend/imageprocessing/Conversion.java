package pdl.backend.imageprocessing;

//import boofcv.alg.color.ColorHsv;
//import boofcv.core.image.ConvertImage;
import java.io.ByteArrayOutputStream;
import boofcv.struct.image.GrayU8;
import javax.imageio.ImageIO;
import boofcv.io.image.ConvertBufferedImage;
import boofcv.struct.image.Planar;
import java.awt.image.BufferedImage;
import java.io.IOException;



public class Conversion {

	public static byte[] convertPlanarEnJPEG(Planar<GrayU8> img) {
		GrayU8 Image = new GrayU8(img.width, img.height);
		for (int i = 0; i < img.width; i++) {
		  for (int j = 0; j < img.height; j++) {
			int result = 0;
			for (int color = 0; color < img.getNumBands(); color++) {
			  result += (int) (((float) img.getBand(color).get(i, j)) * (color == 0 ? 0.3f : (color == 1 ? 0.59f : 0.11f)));
			}
			Image.set(i, j, result);
		  }
		}
		BufferedImage bufferedImage = ConvertBufferedImage.convertTo(Image, null);
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		try {
		  ImageIO.write(bufferedImage, "jpeg", output);
		  return output.toByteArray();
		} catch (IOException e) {
		  throw new RuntimeException("Erreur lors de la conversion de l'image en JPG", e);
		}
	  }

	
	
}
