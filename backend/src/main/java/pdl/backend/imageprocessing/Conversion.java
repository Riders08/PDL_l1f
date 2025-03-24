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
		byte[] data_result = new byte[ img.height * img.width * img.getNumBands()];
		System.out.println("ALLOH POLICE");
		int index = 0;
		for(int i = 0;i<img.getNumBands();i++){
			GrayU8 color = img.getBand(i); 
			for(int j = 0 ;j < img.height * img.width;j++){
				data_result[index++] = color.data[j];
			}
		}
		
		System.out.println("ALLOH POLICE");
		return data_result;
	}

	
	
}
