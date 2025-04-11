package pdl.backend.imageprocessing;

//import boofcv.alg.color.ColorHsv;
//import boofcv.core.image.ConvertImage;

import boofcv.struct.image.GrayS16;
import boofcv.struct.image.GrayU8;

import java.lang.Math;


//import boofcv.struct.image.GrayF32;
import boofcv.struct.image.Planar;



 public class Convolution {

  public static void Contraste(GrayU8 input, GrayU8 output, int alpha, int beta) {
    for (int i = 0; i < input.width; i++) {
      for (int j = 0; j < input.height; j++) {
        int pixel = input.get(i, j);
        int new_pixel = pixel * alpha + beta;
        if(new_pixel > 255){
          new_pixel = 255;
        }else if (new_pixel < 0){
          new_pixel = 0;
        }
        output.set(i, j, new_pixel);
      }
    }
  }

  public static void ContrasteColor(Planar<GrayU8> input, Planar<GrayU8> output, int alpha, int beta) {
    for(int band = 0;band < input.getNumBands();band++){
      for (int i = 0; i < input.width; i++) {
        for (int j = 0; j < input.height; j++) {
          int pixel = input.getBand(band).get(i, j);
          int new_pixel = pixel * alpha + beta;
          if(new_pixel > 255){
            new_pixel = 255;
          }else if (new_pixel < 0){
            new_pixel = 0;
          }
          output.getBand(band).set(i, j, new_pixel);
        }
      }
    }
  }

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

  public static void convolutionModif(GrayU8 input, GrayU8 output, int[][] kernel) {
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
        if(r > 255){
          r = 255;
        } else if(r < 0){
          r =0;
        }
        output.set(x,y,r);
      }
    }
  }

  public static void convolutionModifColor(Planar<GrayU8> input, Planar<GrayU8> output, int[][] kernel) {
    int n = (kernel.length)/2;
    for(int band = 0;band<input.getNumBands();band++){
      for (int x =n; x < input.width - n;x++){
        for (int y =n; y < input.height - n;y++){
          int r=0;
          for(int u = -n;u <= n;u++){
            for(int v = -n; v <= n; v++){
              int pixel = input.getBand(band).get(x + u,y + v);
              int coeff = kernel[u + n][v + n];
              r += pixel * coeff;
            }
          }
          if(r > 255){
            r = 255;
          } else if(r < 0){
            r =0;
          }
          output.getBand(band).set(x,y,r);
        }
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

  public static void gradientImageColor(Planar<GrayU8> input, Planar<GrayU8> output, int[][] kernelX, int[][] kernelY){
    int n = kernelX.length / 2;
    // int n = kernelY / 2;
    for(int band = 0;band < input.getNumBands();band++){
      for(int x = n; x < input.width - n;x++){
        for(int y = n; y < input.height - n ;y++){
          int deltaX = 0;
          int deltaY = 0;
          for( int u = (-n);u<= n ;u++){
            for(int v = (-n);v <= n;v++){
              int pixel = input.getBand(band).get( x + u, y + v);
              deltaX += pixel * kernelX[u + n][v + n];
              deltaY += pixel * kernelY[u + n][v + n];
            }
          }
          int gradientImage = (int)Math.sqrt(( deltaX*deltaX) + ( deltaY* deltaY));
          output.getBand(band).set(x,y,gradientImage);
        }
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

  public static void gradientImageSobelColor(Planar<GrayU8> input, Planar<GrayU8> output){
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
    gradientImageColor(input, output, kernelX, kernelY);
  }

  public static void gradientImagePrewittColor(Planar<GrayU8> input, Planar<GrayU8> output){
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
    gradientImageColor(input, output, kernelX,kernelY);
  }

  public static void gradientImageSharpen(GrayU8 input, GrayU8 output){
    int[][] kernel = {
      { -1, -1, -1 },
      { -1,  9, -1 },
      { -1, -1, -1 }
    };
    convolutionModif(input, output, kernel);;
  }

  public static void gradientImageSharpenColor(Planar<GrayU8> input, Planar<GrayU8> output){
    int[][] kernel = {
      { -1, -1, -1 },
      { -1,  9, -1 },
      { -1, -1, -1 }
    };
    convolutionModifColor(input, output, kernel);
  }

  public static void gradientImageLaplacian(GrayU8 input, GrayU8 output){
    int[][] kernel = {
      {  0, -1,  0 },
      { -1,  4, -1 },
      {  0, -1,  0 }
    };
    convolutionModif(input, output, kernel);;
  }

  public static void gradientImageLaplacianColor(Planar<GrayU8> input, Planar<GrayU8> output){
    int[][] kernel = {
      {  0, -1,  0 },
      { -1,  4, -1 },
      {  0, -1,  0 }
    };
    convolutionModifColor(input, output, kernel);
  }

  /*public static void gradientImageGaussianBlur(GrayU8 input, GrayU8 output) {
    int[][] kernelGaussian = {
      { 1, 2, 1 },
      { 2, 4, 2 },
      { 1, 2, 1 }
    };
    convolutionModif(input, output, kernelGaussian);
  }

  public static void gradientImageGaussianBlurColor(Planar<GrayU8> input, Planar<GrayU8> output) {
    int[][] kernelGaussian = {
      { 1, 2, 1 },
      { 2, 4, 2 },
      { 1, 2, 1 }
    };
    convolutionModifColor(input, output, kernelGaussian);
  }*/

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

  public static void pixeliserImage(GrayU8 input, GrayU8 output, int pixelSize){
    for (int x = 0; x < input.width; x += pixelSize){
      for (int y = 0; y < input.height; y += pixelSize){
        int sumColor = 0;
        int count = 0;
        for (int dx = 0; dx < pixelSize; dx++){
          for (int dy = 0; dy < pixelSize; dy++){
            if (x + dx < input.width && y + dy < input.height) {
              int pixel = input.get(x + dx, y + dy);
              sumColor += pixel;
              count++;
            }
          }
        }
        int averageColor = sumColor / count;
        for (int dx = 0; dx < pixelSize; dx++){
          for (int dy = 0; dy < pixelSize; dy++){
              if (x + dx < input.width && y + dy < input.height) {
                output.set(x + dx, y + dy, averageColor);
            }
          }
        }
      }
    }
  }

  public static void pixeliserImageColor(Planar<GrayU8> input, Planar<GrayU8> output, int pixelSize){
    int numBands = input.getNumBands();
    for (int x = 0; x < input.width; x += pixelSize){
      for (int y = 0; y < input.height; y += pixelSize){
        int[] sumColor = new int[numBands];
        int count = 0;
        for (int dx = 0; dx < pixelSize; dx++){
          for (int dy = 0; dy < pixelSize; dy++){
            if (x + dx < input.width && y + dy < input.height) {
              for (int band = 0; band < numBands; band++) {
                int pixel = input.getBand(band).get(x + dx, y + dy);
                sumColor[band] += pixel;
              }
              count++;
            }
          }
        }
        int[] averageColor = new int[numBands];
        for (int band = 0; band < numBands; band++) {
          averageColor[band] = sumColor[band] / count;
        }
        for (int dx = 0; dx < pixelSize; dx++){
          for (int dy = 0; dy < pixelSize; dy++){
            if (x + dx < input.width && y + dy < input.height) {
              for (int band = 0; band < numBands; band++) {
                output.getBand(band).set(x + dx, y + dy, averageColor[band]);
              }
            }
          }
        }
      }
    }
  }


}