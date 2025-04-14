package pdl.backend.imageprocessing;

import java.awt.image.BufferedImage;
import java.awt.Color;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;
import java.io.IOException;

public class HistogramProcessing {
    
    public static int[] HueAndSaturationHistogram(byte[] image_data, String name) {
        BufferedImage input;
        try {
            input = ImageIO.read(new ByteArrayInputStream(image_data));
        } catch (IOException e) {
            System.err.println("Error reading image data: " + e);
            return null;
        }
        final int REDUCTION_LEVEL = 10;
        final int SATURATION_RANGE = 100 / REDUCTION_LEVEL + 1;
        final int HUE_RANGE = 360 / REDUCTION_LEVEL;
        final int TOTAL_SIZE = HUE_RANGE * SATURATION_RANGE;

        int[] hist = new int[TOTAL_SIZE];
        int max_count = 0;

        for (int y = 0; y < input.getHeight(); ++y) {
            for (int x = 0; x < input.getWidth(); ++x) {
                Color color = new Color(input.getRGB(x, y));
                float[] hsb = Color.RGBtoHSB(color.getRed(), 
                                           color.getGreen(), 
                                           color.getBlue(), null);
                
                int hueDegrees = (int)(hsb[0] * 360) / REDUCTION_LEVEL;
                int satIndex = (int)(hsb[1] * 100) / REDUCTION_LEVEL;

                int index = (hueDegrees * SATURATION_RANGE) + satIndex;

                hist[index]++;
                if (hist[index] > max_count) {
                    max_count = hist[index];
                }
                
            }
        }
        
        double logMax = Math.log(max_count + 1);
        for (int i = 0; i < TOTAL_SIZE; i++) {
            hist[i] = (int) (255.0 * Math.log(hist[i] + 1) / logMax);
        }

        return hist;
    }

    public static int[] RGBHistogram(byte[] image_data) {
        BufferedImage input;
        try {
            input = ImageIO.read(new ByteArrayInputStream(image_data));
        } catch (IOException e) {
            System.err.println("Error reading image data: " + e);
            return null;
        }

        final int REDUCTION_LEVEL = 32;
        final int DIMENSION_SIZE = 256/REDUCTION_LEVEL;
        final int TOTAL_SIZE = DIMENSION_SIZE * DIMENSION_SIZE * DIMENSION_SIZE;

        int[] hist = new int[TOTAL_SIZE];
        int max_count = 0;

        for (int y = 0; y < input.getHeight(); ++y) {
            for (int x = 0; x < input.getWidth(); ++x) {
                Color color = new Color(input.getRGB(x, y));
                int r = color.getRed() / REDUCTION_LEVEL;
                int g = color.getGreen() / REDUCTION_LEVEL;
                int b = color.getBlue() / REDUCTION_LEVEL;
                
                int index = (r * DIMENSION_SIZE * DIMENSION_SIZE) + (g * DIMENSION_SIZE) + b;
                hist[index]++;
                if (hist[index] > max_count) {
                    max_count = hist[index];
                }
            }
        }
        double logMax = Math.log(max_count + 1);
        for (int i = 0; i < TOTAL_SIZE; i++) {
            hist[i] = (int) (255.0 * Math.log(hist[i] + 1) / logMax);
        }
        return hist;
    }
}