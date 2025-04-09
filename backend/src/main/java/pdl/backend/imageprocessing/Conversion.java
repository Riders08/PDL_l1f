package pdl.backend.imageprocessing;

import pdl.backend.Image;
import java.io.ByteArrayInputStream;
import boofcv.alg.color.ColorHsv;
import java.io.ByteArrayOutputStream;

import boofcv.struct.image.GrayF32;
import boofcv.struct.image.GrayU8;
import java.awt.Graphics2D;
import javax.imageio.ImageIO;
import boofcv.io.image.ConvertBufferedImage;
import boofcv.struct.image.Planar;

import java.awt.image.BufferedImage;
import java.io.IOException; 



public class Conversion {
	public static GrayU8 convertDataImageToGrayU8(byte[] imageData) {
		try {
			ByteArrayInputStream bais = new ByteArrayInputStream(imageData);
			BufferedImage bufferedImage = ImageIO.read(bais);
			return ConvertBufferedImage.convertFrom(bufferedImage, (GrayU8) null);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
	public static Planar<GrayU8> ChargerImage(Image image) {
		try {
			ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(image.getData());
			BufferedImage bufferedImage = ImageIO.read(byteArrayInputStream);
			if (bufferedImage.getColorModel().getNumComponents() == 1) {
				BufferedImage rgbImage = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(), BufferedImage.TYPE_INT_RGB);
				Graphics2D g2d = rgbImage.createGraphics();
				g2d.drawImage(bufferedImage, 0, 0, null);
				g2d.dispose();
				bufferedImage = rgbImage;
			}
			int numBands = bufferedImage.getColorModel().getNumComponents();
			Planar<GrayU8> planar = new Planar<>(GrayU8.class, image.getWidth(), image.getHeight(), numBands);
			ConvertBufferedImage.convertFrom(bufferedImage, planar, true);
			return planar;
		} catch (IOException e) {
			e.printStackTrace();
			System.out.println("Erreur lors de la conversion de l'image : " + e.getMessage());
			return null;
		}
	}
	public static byte[] convertRGBEnJPEG(Planar<GrayU8> img) {
	  	BufferedImage bufferedImage = ConvertBufferedImage.convertTo_U8(img, null, true);
		ByteArrayOutputStream input = new ByteArrayOutputStream();
		try {
			ImageIO.write(bufferedImage, "jpeg", input);
			return input.toByteArray();
		} catch (IOException e) {
			e.printStackTrace(); 
			return null;
		}
	}
	public static Planar<GrayF32> convertHSV(Image image) {
		try{
			BufferedImage input_color = ImageIO.read(new ByteArrayInputStream(image.getData()));
			int numBands = input_color.getColorModel().getNumComponents();
			Planar<GrayF32> image_hsv =  ConvertBufferedImage.convertFromPlanar(input_color, null, true,GrayF32.class);			
			Planar<GrayF32> output_hsv = new Planar<>(GrayF32.class, image.getWidth(), image.getHeight(), numBands);
 			ColorHsv.rgbToHsv(image_hsv, output_hsv);;
			return output_hsv;
		} catch(IOException e){
			e.printStackTrace();
			return null;
		}
	}
	public static byte[] convertHSVEnJPEG(Planar<GrayF32> img, String extension) {
		BufferedImage bufferedImage = ConvertBufferedImage.convertTo_F32(img,null,false);
		ByteArrayOutputStream input = new ByteArrayOutputStream();
		try {
		  ImageIO.write(bufferedImage, "jpeg", input);
		  return input.toByteArray();
		} catch (IOException e) {
		  e.printStackTrace();
		  return null;
		}
 	}
	 public static byte[] convertPNGToJPEG(byte[] pngData) throws IOException {
		BufferedImage pngImage = ImageIO.read(new ByteArrayInputStream(pngData));
		if (pngImage.getColorModel().hasAlpha()) {
			BufferedImage newImage = new BufferedImage(pngImage.getWidth(), pngImage.getHeight(), BufferedImage.TYPE_INT_RGB);
			Graphics2D g2d = newImage.createGraphics();
			g2d.drawImage(pngImage, 0, 0, null);
			g2d.dispose();
			pngImage = newImage;
		}
		ByteArrayOutputStream jpegOutputStream = new ByteArrayOutputStream();
		ImageIO.write(pngImage, "jpeg", jpegOutputStream);
		return jpegOutputStream.toByteArray();
	}
	public static Planar<GrayU8> resizeImage(Planar<GrayU8> input, int new_width, int new_height) {
		Planar<GrayU8> resized = new Planar<>(GrayU8.class, new_width, new_height, input.getNumBands());
		for (int y = 0; y < new_height; y++) {
			for (int x = 0; x < new_width; x++) {
				int X = x * input.width / new_width;
				int Y = y * input.height / new_height;
				for (int band = 0; band < input.getNumBands(); band++) {
					resized.getBand(band).set(x, y, input.getBand(band).get(X, Y));
				}
			}
		}
		return resized;
	}

	public static Planar<GrayU8> RecadrerImage(Planar<GrayU8> input, int x, int y, int width, int height) {
		width = Math.min(width, input.width - x);
		height = Math.min(height, input.height - y);
		Planar<GrayU8> recadre = new Planar<>(GrayU8.class, width, height, input.getNumBands());
	
		for (int band = 0; band < input.getNumBands(); band++) {
			GrayU8 inputBand = input.getBand(band);
			GrayU8 outputBand = recadre.getBand(band);
			for (int j = 0; j < height; j++) {
				for (int i = 0; i < width; i++) {
					outputBand.set(i, j, inputBand.get(x + i, y + j));
				}
			}
		}
		return recadre;
	}
	
}
