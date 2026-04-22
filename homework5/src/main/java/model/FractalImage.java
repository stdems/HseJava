package model;

public class FractalImage {
    public int width;
    public int height;
    public Pixel[] data;

    private FractalImage(int width, int height, Pixel[] data) {
        this.width = width;
        this.height = height;
        this.data = data;
    }

    public static FractalImage create(int width, int height) {
        Pixel[] data = new Pixel[width * height];
        for (int i = 0; i < data.length; i++) {
            data[i] = new Pixel();
        }
        return new FractalImage(width, height, data);
    }

    public Pixel pixel(int x, int y) {
        return data[y * width + x];
    }

    public boolean contains(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
}
