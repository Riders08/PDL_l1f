package pdl.backend.imageprocessing;


import boofcv.struct.image.Planar;
import java.awt.image.BufferedImage;

import boofcv.struct.image.GrayU8;
//import boofcv.struct.image.Planar;
import boofcv.io.image.ConvertBufferedImage;
import boofcv.struct.image.GrayF32;
import java.awt.Graphics2D;


public class GrayLevelProcessing {

	public static void threshold(GrayU8 input, int t) {
		for (int y = 0; y < input.height; y++) {
			for (int x = 0; x < input.width; x++) {
				int gl = input.get(x, y);
				if (gl < t) {
					gl = 0;
				} else { 
					gl = 255;
				}
				input.set(x, y, gl);
			}
		}
	}
	
	public static void thresholdColorTest(Planar<GrayU8> input, int t) {
		for (int i = 0; i < input.getNumBands(); ++i){
			for (int x = 0; x < input.width; x++) {
				for (int y = 0; y < input.height; y++) {
					int gl = input.getBand(i).get(x, y);	
					if (gl < t) {
						gl = 0;
					} else {
						gl = 255;
					}
					input.getBand(i).set(x, y,gl);
				}
			}
		}
	}

	public static void modification_negatif(GrayU8 input,GrayU8 output) {
		for (int y = 0; y < input.height; y++) {
			for (int x = 0; x < input.width; x++) {
				int pixel = input.get(x, y);
				int new_pixel = 255 - pixel; 
				output.set(x, y, new_pixel);
			}
		}
	}

	public static void modification_negatif_color(Planar<GrayU8> input, Planar<GrayU8> output) {
		for (int i = 0; i < input.getNumBands(); ++i){
			for (int x = 0; x < input.width; x++) {
				for (int y = 0; y < input.height; y++) {
					int pixel = input.getBand(i).get(x, y);	
					int new_pixel = 255 - pixel;
					output.getBand(i).set(x, y,new_pixel);
				}
			}
		}
	}

	public static void miroir_effect(GrayU8 input,GrayU8 output, boolean sens) {
		for (int y = 0; y < input.height; y++) {
			for (int x = 0; x < input.width; x++) {
				int pixel = input.get(x, y);
				if (sens == true){
					int miroirX = input.width - 1 - x; 
					output.set(miroirX, y, pixel);
				}else{
					int miroirY = input.height - 1 - y; 
					output.set(x, miroirY, pixel);
				}
			}
		}
	}

	public static void miroir_effect_color(Planar<GrayU8> input, Planar<GrayU8> output, boolean sens) {
		for (int i = 0; i < input.getNumBands(); ++i){
			for (int x = 0; x < input.width; x++) {
				for (int y = 0; y < input.height; y++) {
					int pixel = input.getBand(i).get(x, y);	
					if(sens == true){
						int miroirX = input.width - 1 -x;
						output.getBand(i).set(miroirX, y,pixel);
					}else{
						int miroirY = input.height - 1 - y;
						output.getBand(i).set(x, miroirY,pixel);
					}
				}
			}
		}
	}

	public static void modification_luminosity(GrayU8 image,int delta){
		for(int i = 0 ;i<image.width;i++){
			for(int j = 0 ;j<image.height;j++){
				int pixel = image.get(i, j);
				int newPixel = pixel + delta;
				if (newPixel > 255) {
					newPixel = 255; 
				} else if (newPixel < 0) {
					newPixel = 0;
				}
				image.set(i, j, newPixel);
			}
		}
	}
	
	public static void modification_luminosity_color(Planar<GrayU8> image, int delta) {
		for( int color = 0;color < image.getNumBands() ;color++ ){
			for (int i = 0; i < image.height; i++) {
				for (int j = 0; j < image.width; j++) {
					int pixel = image.getBand(color).get(j, i);
					if ((pixel + delta) <= 255 && (pixel + delta) >= 0) {
						int modification_luminosity = pixel + delta;
						image.getBand(color).set(j, i, modification_luminosity);
					}
					else if ((pixel + delta) > 255){
						int modification_luminosity = 255;
						image.getBand(color).set(j, i, modification_luminosity);
					}
					else if((pixel + delta) < 0) {
						int modification_luminosity = 0;
						image.getBand(color).set(j, i, modification_luminosity);
					}
				}
			}
		}
	}

	public static Planar<GrayU8> rotateImage(Planar<GrayU8> input, double angleDegrees) {
		BufferedImage inputBuffered = ConvertBufferedImage.convertTo_U8(input, null, true);
		BufferedImage rotated = new BufferedImage(input.width, input.height, BufferedImage.TYPE_INT_RGB);
		Graphics2D g2d = rotated.createGraphics();

		g2d.translate(input.width / 2.0, input.height / 2.0);
		g2d.rotate(Math.toRadians(angleDegrees));
		g2d.translate(-input.width / 2.0, -input.height / 2.0);
		g2d.drawImage(inputBuffered, 0, 0, null);
		g2d.dispose();
		
		Planar<GrayU8> output = new Planar<>(GrayU8.class, rotated.getWidth(), rotated.getHeight(), input.getNumBands());
		ConvertBufferedImage.convertFrom(rotated, output, true);
		return output;
	}

		
	public static void extension_image_optimal(GrayU8 image){
		int min = image.get(0, 0);
		int max = image.get(0, 0);
		int[] LUT = new int[256] ;
		for (int i = 0; i < image.width; i++) {
			for (int j = 0; j < image.height; j++) {
				int pixel = image.get(i,j);
				if (pixel < min) {
					min = image.get(i,j);
				} else if (pixel > max) {
					max = image.get(i,j);
				}
			}
		}
		for (int i = 0; i < LUT.length; i++) {
			LUT[i] = (255)*(i - min)/(max - min);
		}
		for (int i = 0; i < image.width; i++) {
			for (int j = 0; j < image.height; j++) {
				int pixel = image.get(i,j);
				int l_ = LUT[pixel];
				image.set(i,j, l_);
			}
		}
	}

	public static void extension_image_color(Planar<GrayU8> image) {
		for (int color = 0; color < image.getNumBands(); color++) {
			int min = image.getBand(color).get(0, 0);
			int max = image.getBand(color).get(0, 0);
			for (int i = 0; i < image.height; i++) {
				for (int j = 0; j < image.width; j++) {
					int pixel = image.getBand(color).get(j, i);
					if (pixel < min) {
						min = image.getBand(color).get(j, i);
					} else if (pixel > max) {
						max = image.getBand(color).get(j, i);
					}
				}
			}
			for (int i = 0; i < image.height; i++) {
				for (int j = 0; j < image.width; j++) {
					int pixel = image.getBand(color).get(j, i);
					int l_ = (255 * (pixel - min)) / (max - min);
					image.getBand(color).set(j, i, l_);
				}
			}
		}
	}

	public static void histogram_image(GrayU8 image){
		int[] histo = new int[256];
		for (int i = 0;i<image.height;i++){
			for(int j = 0;j<image.width;j++){
				int pixel = image.get(j,i);
				histo[pixel]++;
			}
		}
		int[] histo_cumul = new int[256];
		histo_cumul[0] = histo[0];
		for (int i = 1;i<histo_cumul.length;i++){
			histo_cumul[i] = histo[i] + histo_cumul[i-1];
		}
		int[] LUT = new int[256];
		for(int i = 0;i<LUT.length;i++){
			LUT[i] = (histo_cumul[i]*255)/(image.height * image.width);
		}
		for (int i = 0; i < image.height; i++) {
			for (int j = 0; j < image.width; j++) {
				int pixel = image.get(j, i);
				int l_ = LUT[pixel];
				image.set(j, i, l_);
			}
		}
	}

	public static void histogram_image_color(Planar<GrayU8> image){
		int[] histo = new int[256];
		for(int color = 0;color < image.getNumBands();color++){
			for (int i = 0;i<image.height;i++){
				for(int j = 0;j<image.width;j++){
					int pixel = image.getBand(color).get(j,i);
					histo[pixel]++;
				}
			}
		}
		int[] histo_cumul = new int[256];
		histo_cumul[0] = histo[0];
		for (int i = 1;i<histo_cumul.length;i++){
			histo_cumul[i] = histo[i] + histo_cumul[i-1];
		}
		int[] LUT = new int[256];
		for(int i = 0;i<LUT.length;i++){
			LUT[i] = (histo_cumul[i]*255)/(image.height * image.width);
		}
		for(int color = 0;color < image.getNumBands();color++){
			for (int i = 0; i < image.height; i++) {
				for (int j = 0; j < image.width; j++) {
					int pixel = image.getBand(color).get(j, i);
					int l_ = LUT[pixel];
					image.getBand(color).set(j, i, l_);
				}
			}
		}
	}
	
	private static float conversionDegToRad(int degres){
		float radian = (float) (degres * (Math.PI / 180));
		return radian;
	}

	
	public static void filter_HSV(Planar<GrayF32> input, Planar<GrayF32> output, int teinte, float saturation, float valeur) {
		if ( teinte < 0 || teinte > 360){
			System.err.println("Erreur teinte selectionnée, l'intervalle est entre 0 et 360");
			return;
		}
		if ( saturation < 0.0 || saturation > 1.0 || valeur < 0.0 ){
			System.err.println("Attention la saturation et la valeur est sensé être entre l'intervalle est entre 0 et 1(sauf pour valeur +1 possible et normal)");
		}
		float new_teinte = conversionDegToRad(teinte);
		for (int x = 0; x < input.width; x++) {
			for (int y = 0; y < input.height; y++) {
				float s = input.getBand(1).get(x, y);
				float v = input.getBand(2).get(x, y);
				float fvaleur = v * valeur;
				float fsaturation = s * saturation;
				float fteinte = (new_teinte) % ((float) (2 * Math.PI));
				if (fteinte < 0) {
					fteinte += (float) (2 * Math.PI);
				}
				if (fsaturation > 1.0f) {
					fsaturation = 1.0f;
				}

				output.getBand(0).set(x, y, fteinte);
				output.getBand(1).set(x, y, fsaturation);
				output.getBand(2).set(x, y, fvaleur);
			}
		}
	}
	
	
	
	public static void filter_rgb(Planar<GrayU8> input, Planar<GrayU8> output, int red, int green, int blue){
		if ( red < 0 || red > 255 || green < 0 || green > 255 || blue < 0 || blue > 255){
		  System.err.println("error value RBG");
		  return;
		}
		for(int x = 0;x<input.width;x++){
		  for(int y = 0;y<input.height;y++){
			int r = input.getBand(0).get(x, y);
            int g = input.getBand(1).get(x, y);
            int b = input.getBand(2).get(x, y);
			int fred = r + red;
			int fgreen = g + green;
			int fblue = b + blue;
            if(fred >255){
				fred = 255;
			} else if(fred < 0){
				fred = 0;
			}
			if(fgreen >255){
				fgreen = 255;
			} else if(fgreen < 0){
				fgreen = 0;
			}
			if(fblue >255){
				fblue = 255;
			}else if(fblue < 0){
				fblue = 0;
			}
            output.getBand(0).set(x, y, fred);
            output.getBand(1).set(x, y, fgreen);
            output.getBand(2).set(x, y, fblue);
		  }
		}
	}

	public static void filter_ancien(Planar<GrayU8> input, Planar<GrayU8> output){
		for(int x = 0;x<input.width;x++){
		  for(int y = 0;y<input.height;y++){
			int r = input.getBand(0).get(x, y);
            int g = input.getBand(1).get(x, y);
            int b = input.getBand(2).get(x, y);
			int fred = (int)( r * 0.393) + (int)(g *0.769) + (int)(b * 0.189);
			int fgreen = (int)(r * 0.349) + (int)(g * 0.686) + (int)(b * 0.168);
			int fblue = (int)(r * 0.272) + (int)(g * 0.534) + (int)(b * 0.131);
            if(fred >255){
				fred = 255;
			} else if(fred < 0){
				fred = 0;
			}
			if(fgreen >255){
				fgreen = 255;
			} else if(fgreen < 0){
				fgreen = 0;
			}
			if(fblue >255){
				fblue = 255;
			}else if(fblue < 0){
				fblue = 0;
			}
            output.getBand(0).set(x, y, fred);
            output.getBand(1).set(x, y, fgreen);
            output.getBand(2).set(x, y, fblue);
		  }
		}
	}
	
	public static void histogramTeintes(Planar<GrayF32> image){
		int[] histo = new int[360];
		for(int i=0; i<image.width;i++){
			for(int j =0; j<image.height; j++){
				int teinte = (int) image.getBand(0).get(i, j);
				if (teinte >= 0 && teinte < 360) {
					histo[teinte]++;
				}
			}
		}
	
		int[] histoCumul = new int[360];
		histoCumul[0] = histo[0];
		for(int i=1; i<histoCumul.length;i++){
			histoCumul[i] = histo[i] + histoCumul[i-1];
		}
	
		int totalPixels = image.width*image.height;
		int[] LUT = new int[360];
		for(int i=0; i<LUT.length;i++){
			LUT[i] = (histoCumul[i] * 359)/totalPixels;
		}
	
		for(int i=0; i < image.width;i++){
			for(int j = 0; j <image.height;j++){
				int teinte = (int) image.getBand(0).get(i, j);
				if (teinte >= 0 && teinte < 360){
				  int newteinte = LUT[teinte];
				  image.getBand(0).set(i, j, newteinte);
				}
			}
		}
	}
	
	  public static void histogram2DTeinteSaturation(Planar<GrayF32> image) {
		int[][] histo2D = new int[360][101]; // 360 car fermée et 101 car 100 ouvert
	
		for(int i = 0; i < image.width; i++){
		  for(int j = 0; j < image.height; j++){
			int teinte = (int) image.getBand(0).get(i,j);  
			float saturation = image.getBand(1).get(i,j);  
			int saturationInt = (int) (saturation * 100);
				
			if (teinte >= 0 && teinte < 360 && saturationInt >= 0 && saturationInt <= 100) {
			  histo2D[teinte][saturationInt]++;
			}
		  }
		}
		GrayU8 output = new GrayU8(360, 101); 
		for(int teinte = 0; teinte < 360; teinte++) {
		  for(int saturation =0; saturation <= 100; saturation++) {
			int value = Math.min(255, (int) (histo2D[teinte][saturation] * 255.0 / (image.width * image.height)));
			output.set(teinte, saturation, value);
		  }
		}
	  }
    
}