package pdl.backend.imageprocessing;

//import boofcv.alg.color.ColorHsv;
//import boofcv.core.image.ConvertImage;
import boofcv.io.image.UtilImageIO;
import java.io.ByteArrayOutputStream;
import boofcv.struct.image.GrayS16;
import boofcv.struct.image.GrayU8;

import java.lang.Math;

import javax.imageio.ImageIO;

//import boofcv.struct.image.GrayF32;
import boofcv.io.image.ConvertBufferedImage;
import boofcv.struct.image.Planar;
import java.awt.image.BufferedImage;
import java.io.IOException;


 
public class Convolution {

  public static void meanFilter(GrayU8 input, GrayU8 output, int size) {
    int rayon = size / 2;
    for (int i = rayon; i < input.width - rayon; i++) {
      for (int j = rayon; j < input.height - rayon; j++) {
        int sum = 0;
        for (int x = (i - rayon); x <= (i + rayon); x++) {
          for (int y = (j - rayon); y <= (j + rayon); y++) {
            sum += input.get(x, y);
          }
        }
        output.set(i, j, (sum / (size * size)));
      }
    }
  }

  public static void meanFilterColor(Planar<GrayU8> input, Planar<GrayU8> output, int size) {
    int rayon = size / 2;
    for (int band = 0; band < input.getNumBands(); ++band) {
      for (int y =rayon; y < input.height - rayon; ++y) {
        for (int x = rayon; x < input.width - rayon; ++x) {
          int color = 0;
          int count = 0;
          for (int j = y - rayon; j <= y +rayon ; j++) {
            for (int i = x - rayon; i <= x + rayon; i++) {
              color += input.getBand(band).get(i, j);
              count++;
            }
          }
          output.getBand(band).set(x, y, (color / count));
        }
      }
    }
  }

  public static void convolution(GrayU8 input, GrayS16 output, int[][] kernel) {
    int n = (kernel.length)/2;
    for (int x =n; x < input.width - n;x++){
      for (int y =n; y < input.height - n;y++){
        int r=0;
        for(int u = -n;u <= n;u++){
          for(int v = -n; v <= n; v++){
            int pixel = input.get(x + u,y + v);
            int coeff = kernel[u + n][v + n];
            r += pixel * coeff; 
          }
        }
        output.set(x,y,r);
      }
    }
  }

  public static void gradientImage(GrayU8 input, GrayU8 output, int[][] kernelX, int[][] kernelY){
    int n = kernelX.length / 2;
    // int n = kernelY / 2;
    for(int x = n; x < input.width - n;x++){
      for(int y = n; y < input.height - n ;y++){
        int deltaX = 0;
        int deltaY = 0;
        for( int u = (-n);u<= n ;u++){
          for(int v = (-n);v <= n;v++){
            int pixel = input.get( x + u, y + v );
            deltaX += pixel * kernelX[u + n][v + n];
            deltaY += pixel * kernelY[u + n][v + n];
          }
        }
        int gradientImage = (int)Math.sqrt(( deltaX*deltaX) + ( deltaY* deltaY));
        output.set(x,y,gradientImage);
      }
    }
  }

  public static void gradientImageSobel(GrayU8 input, GrayU8 output){
    int[][] kernelX = {
      {-1, 0, 1},
      {-2, 0, 2},
      {-1, 0, 1}
    };
    int[][] kernelY = {
      {-1, -2, -1},
      {0, 0, 0},
      {1, 2, 1}
    };
    gradientImage(input, output, kernelX, kernelY);
  }

  public static void gradientImagePrewitt(GrayU8 input, GrayU8 output){
    int[][] kernelX = {
      { -1, 0, 1 },
      { -1, 0, 1 },
      { -1, 0, 1 }
    };
    int[][] kernelY = {
      { -1, -1, -1 },
      { 0, 0, 0 },
      { 1, 1, 1 }
    };
    gradientImage(input, output, kernelX,kernelY);
  }

  public static void Griser(Planar<GrayU8> image,Planar<GrayU8> output_image){
    float[] moyen = {0.3f,0.59f,0.11f};
    for (int i = 0; i < image.width ; i++) {
      for (int j = 0; j < image.height ; j++) {
        int result = 0;
        for (int color = 0; color < image.getNumBands(); color++) {
          result += (int) (((float) image.getBand(color).get(i, j)) * moyen[color]);
        }
        for (int color = 0; color < image.getNumBands(); color++) {
          output_image.getBand(color).set(i, j, result);
        }
      }
    }
  }
}