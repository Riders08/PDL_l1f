package pdl.backend.imageprocessing;

import java.util.List;
import java.sql.Array;

import org.springframework.jdbc.core.JdbcTemplate;

public class HistogramMatching {

    private static JdbcTemplate jdbcTemplate;
    
    static final String TABLE_NAME = "image_repository";

    private static int[][] hueHistogramThreshold(int[][] hist, int threshold) {
        int[][] thresholdedHist = new int[hist.length][hist[0].length];
        for (int hue = 0; hue < hist.length; hue++) {
            for (int sat = 0; sat < hist[0].length; sat++) {
                if (hist[hue][sat] > threshold) {
                    thresholdedHist[hue][sat] = 255;
                } else {
                    thresholdedHist[hue][sat] = 0;
                }
            }
        }
        return thresholdedHist;
    }

    private static int[][][] RGBHistogramThreshold(int[][][] hist, int threshold) {
        int[][][] thresholdedHist = new int[hist.length][hist[0].length][hist[0][0].length];
        for (int r = 0; r < hist.length; r++) {
            for (int g = 0; g < hist[0].length; g++) {
                for (int b = 0; b < hist[0][0].length; b++) {
                    if (hist[r][g][b] > threshold) {
                        thresholdedHist[r][g][b] = 255;
                    } else {
                        thresholdedHist[r][g][b] = 0;
                    }
                }
            }
        }
        return thresholdedHist;
    }
    
    public static String[] Matching2dHistogram(int[][] hist, int range) {

        String sql = "SELECT id FROM " + TABLE_NAME;
        List<Integer> imageIds = jdbcTemplate.queryForList(sql, Integer.class);
        int num_images = imageIds.size();

        if (range > num_images) {
            range = num_images;
        }
        String[] best_match = new String[range];
        int[] best_match_score = new int[range];
        for (int i = 0; i < range; i++) {
            best_match_score[i] = Integer.MAX_VALUE;
        }

        hist = hueHistogramThreshold(hist, 100);

        for (Integer image_id : imageIds) {

            int current_diff_score = 0;

            sql = "SELECT histogram_2d FROM " + TABLE_NAME + " WHERE id = ?";
            int[][] compared_hist = jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
                Array array = rs.getArray("histogram_2d");
                return (int[][]) array.getArray();
            }, image_id);

            compared_hist = hueHistogramThreshold(compared_hist, 100);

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

    public static String[] Matching3dHistogram(int[][][] hist, int range) {

        String sql = "SELECT id FROM " + TABLE_NAME;
        List<Integer> imageIds = jdbcTemplate.queryForList(sql, Integer.class);
        int num_images = imageIds.size();

        if (range > num_images) {
            range = num_images;
        }
        String[] best_match = new String[range];
        int[] best_match_score = new int[range];
        for (int i = 0; i < range; i++) {
            best_match_score[i] = Integer.MAX_VALUE;
        }

        hist = RGBHistogramThreshold(hist, 100);

        for (Integer image_id : imageIds) {

            int current_diff_score = 0;

            sql = "SELECT histogram_3d FROM " + TABLE_NAME + " WHERE id = ?";
            int[][][] compared_hist = jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
                Array array = rs.getArray("histogram_3d");
                return (int[][][]) array.getArray();
            }, image_id);

            compared_hist = RGBHistogramThreshold(compared_hist, 100);

            for (int r = 0; r < hist.length; r++) {
                for (int g = 0; g < hist[0].length; g++) {
                    for (int b = 0; b < hist[0][0].length; b++) {
                        int diff = Math.abs(hist[r][g][b] - compared_hist[r][g][b]);
                        current_diff_score += diff;
                    }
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
