package pdl.backend.imageprocessing;

import java.awt.image.BufferedImage;
import java.awt.Color;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;
import java.io.IOException;

public class HistogramProcessing {
    
    public static int[][] HueAndSaturationHistogram(byte[] image_data) {
        BufferedImage input;
        try {
            input = ImageIO.read(new ByteArrayInputStream(image_data));
        } catch (IOException e) {
            System.err.println("Error reading image data: " + e);
            return null;
        }
        final int REDUCTION_LEVEL;
        final int SATURATION_RANGE = 100;
        final int HUE_RANGE = 360;

        int[][] hist = new int[HUE_RANGE][SATURATION_RANGE];
        int max_count = 0;

        for (int y = 0; y < input.getHeight(); ++y) {
            for (int x = 0; x < input.getWidth(); ++x) {
                Color color = new Color(input.getRGB(x, y));
                
                float[] hsb = Color.RGBtoHSB(color.getRed(), 
                                           color.getGreen(), 
                                           color.getBlue(), null);
                
                int hueDegrees = (int)(hsb[0] * 360) % 360;
                if (hueDegrees < 0) hueDegrees += HUE_RANGE;
                
                int satIndex = (int)(hsb[1] * (SATURATION_RANGE-1));
                
                hist[hueDegrees][satIndex]++;
                if (hist[hueDegrees][satIndex] > max_count) {
                    max_count = hist[hueDegrees][satIndex];
                }
            }
        }

        int [][] simplifiedHist = new int[HUE_RANGE][SATURATION_RANGE];
        
        double logMax = Math.log(max_count + 1);
        
        for (int h = 0; h < HUE_RANGE; h++) {
            for (int s = 0; s < SATURATION_RANGE; s++) {
                int intensity = (int)(255.0 * Math.log(hist[h][s] + 1) / logMax);
                simplifiedHist[h][s] = intensity;
            }
        }

        return simplifiedHist;
    }

    public static int[][][] RGBHistogram(byte[] image_data) {
        BufferedImage input;
        try {
            input = ImageIO.read(new ByteArrayInputStream(image_data));
        } catch (IOException e) {
            System.err.println("Error reading image data: " + e);
            return null;
        }
        final int REDUCTION_LEVEL = 8;
        int[][][] smallhist = new int[256/REDUCTION_LEVEL][256/REDUCTION_LEVEL][256/REDUCTION_LEVEL];
        int max_count = 0;
        for (int y = 0; y < input.getHeight(); ++y) {
            for (int x = 0; x < input.getWidth(); ++x) {
                Color color = new Color(input.getRGB(x, y));
                int r = color.getRed() / REDUCTION_LEVEL;
                int g = color.getGreen() / REDUCTION_LEVEL;
                int b = color.getBlue() / REDUCTION_LEVEL;
                smallhist[r][g][b]++;
                if (smallhist[r][g][b] > max_count) {
                    max_count = smallhist[r][g][b];
                }
            }
        }
        int[][][] simplifiedHist = new int[32][32][32];
        double logMax = Math.log(max_count + 1);
        for (int r = 0; r < 32; r++) {
            for (int g = 0; g < 32; g++) {
                for (int b = 0; b < 32; b++) {
                    int intensity = (int)(255.0 * Math.log(smallhist[r][g][b] + 1) / logMax);
                    simplifiedHist[r][g][b] = intensity;
                }
            }
        }
        return simplifiedHist;
    }
}