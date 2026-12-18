package com.renderer.fonts;

import com.renderer.Texture;
import org.joml.Vector2f;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.util.HashMap;
import java.util.Map;

public class FontTexture {
    // Glyphs are drawn this large so that they stay sharp on high-density screens.
    private static final int ATLAS_POINTS = 96;
    private static final int PADDING = 8;

    private float scale;
    private Font font;
    private String charSetName;
    private Map<Character, CharInfo> charMap;
    private float lineHeight;

    private Texture texture;
    private int width, height;

    public FontTexture(Font font, String charSetName) {
        this.scale = (float) ATLAS_POINTS / font.getSize();
        this.font = font.deriveFont((float) ATLAS_POINTS);
        this.charSetName = charSetName;
        this.charMap = new HashMap<>();

        // This guy sets the texture and line height
        buildTexture();
    }

    public float getWidthOf(char c) {
        return charMap.get(c).getWidth() / scale;
    }

    public float getLineHeight() {
        return this.lineHeight;
    }

    public float getWidthOf(String str) {
        float width = 0.0f;
        for (char c : str.toCharArray()) {
            width += getWidthOf(c);
        }
        return width;
    }

    public Texture getTexture() {
        return this.texture;
    }

    public Vector2f[] getTexCoords(char c) {
        return charMap.get(c).getTexCoords();
    }

    private String getAllAvailableChars(String charsetName) {
        CharsetEncoder ce = Charset.forName(charsetName).newEncoder();
        StringBuilder result = new StringBuilder();
        for (char c = 0; c < Character.MAX_VALUE; c++) {
            if (ce.canEncode(c)) {
                result.append(c);
            }
        }

        return result.toString();
    }

    private void buildTexture() {
        // Get the font metrics for each character for the selected font by using image
        BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2D = img.createGraphics();
        g2D.setFont(font);
        FontMetrics fontMetrics = g2D.getFontMetrics();

        String allChars = getAllAvailableChars(charSetName);
        int rowLength = (int)Math.sqrt(allChars.length()) + 1;
        this.width = 0;
        this.height = fontMetrics.getHeight();
        this.lineHeight = fontMetrics.getHeight() / scale;
        int x = 0;
        int y = 0;
        for (char c : allChars.toCharArray()) {
            // Get the size for each character and update the global image size
            CharInfo charInfo = new CharInfo(x, y, fontMetrics.charWidth(c), fontMetrics.getHeight(),
                    fontMetrics.getDescent());
            charMap.put(c, charInfo);
            width = Math.max(x + fontMetrics.charWidth(c) + PADDING, width);

            x += charInfo.getWidth() + PADDING;
            if (x > fontMetrics.getFont().getSize() * rowLength) {
                x = 0;
                y += fontMetrics.getHeight() * 1.4f;
                height += fontMetrics.getHeight() * 1.4f;
            }
        }

        for (char c : charMap.keySet()) {
            charMap.get(c).makeTexCoords(width, height);
        }

        g2D.dispose();

        // Create the image associated to the charset
        img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        g2D = img.createGraphics();
        g2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2D.setFont(font);
        g2D.setColor(Color.WHITE);
        for (char c : charMap.keySet()) {
            g2D.drawString("" + c, charMap.get(c).getSourceX(), charMap.get(c).getSourceY());
        }
        g2D.dispose();

        // Keep transparent pixels white too, or smoothing gives letters dark edges.
        for (int py = 0; py < img.getHeight(); py++) {
            for (int px = 0; px < img.getWidth(); px++) {
                img.setRGB(px, py, img.getRGB(px, py) | 0x00FFFFFF);
            }
        }

        // Uncomment for testing purposes if you need to check if font is generating properly
//        try {
//            File file =  new java.io.File("temp.png");
//            ImageIO.write(img, "png", file);
//        } catch (IOException e) {
//            e.printStackTrace();
//            System.exit(-1);
//        }

        this.texture = new Texture(img, true);
        this.texture.smooth();
    }
}
