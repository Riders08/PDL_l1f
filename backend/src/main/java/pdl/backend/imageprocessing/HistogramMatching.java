package pdl.backend.imageprocessing;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.springframework.jdbc.core.JdbcTemplate;

public class HistogramMatching {

    private static JdbcTemplate jdbcTemplate;
    
    static final String TABLE_NAME = "image_repository";

    private static int[][] histogramThreshold(int[][] hist, int threshold) {
        int[][] thresholdedHist = new int[hist.length][hist[0].length];
        for (int i = 0; i < hist.length; i++) {
            for (int j = 0; j < hist[0].length; j++) {
                if (hist[i][j] > threshold) {
                    thresholdedHist[i][j] = 255;
                } else {
                    thresholdedHist[i][j] = 0;
                }
            }
        }
        return thresholdedHist;
    }
    
    public static String[] Matching2dHistogram(int[][] hist, int range) {

        String sql = "SELECT COUNT(*) FROM " + TABLE_NAME;
        int num_images = jdbcTemplate.queryForObject(sql, Integer.class);

        if (range > num_images) {
            range = num_images;
        }
        String[] best_match = new String[range];
        int[] best_match_score = new int[range];
        for (int i = 0; i < range; i++) {
            best_match_score[i] = Integer.MAX_VALUE;
        }

        hist = histogramThreshold(hist, 100);

        for (int image_id = 0; image_id < num_images; image_id++) {

            int current_diff_score = 0;

            sql = "SELECT histogram_2d FROM " + TABLE_NAME + " WHERE id = ?";
            int[][] compared_hist = jdbcTemplate.queryForObject(sql, int[][].class, image_id);

            compared_hist = histogramThreshold(compared_hist, 100);

            for (int hue = 0; hue < hist.length; hue++) {
                for (int sat = 0; sat < hist[0].length; sat++) {
                    int diff = Math.abs(hist[hue][sat] - compared_hist[hue][sat]);
                    current_diff_score += diff;
                }
            }

            for (int score_rank = 0; score_rank < range; score_rank++) {
                if (current_diff_score < best_match_score[score_rank]) {

                    for (int shift = range - 1; shift > score_rank; shift--) {
                        best_match_score[shift] = best_match_score[shift - 1];
                        best_match[shift] = best_match[shift - 1];
                    }

                    best_match_score[score_rank] = current_diff_score;

                    sql = "SELECT name FROM " + TABLE_NAME + " WHERE id = ?";
                    best_match[score_rank] = jdbcTemplate.queryForObject(sql, String.class, image_id);
                    
                    break;
                }
            }
        }

        return best_match;
    }
}
