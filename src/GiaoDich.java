import java.io.Serializable;

// Triển khai Serializable để có thể ghi đè đối tượng này vào File dễ dàng
public class GiaoDich implements Serializable {
    private static final long serialVersionUID = 1L;

    private String ngay;
    private String noiDung;
    private double soTien;
    private boolean laKhoanChi; // true nếu là chi, false nếu là thu

    public GiaoDich(String ngay, String noiDung, double soTien, boolean laKhoanChi) {
        this.ngay = ngay;
        this.noiDung = noiDung;
        this.soTien = soTien;
        this.laKhoanChi = laKhoanChi;
    }

    // Các hàm Getter để lấy dữ liệu hiển thị
    public String getNgay() { return ngay; }
    public String getNoiDung() { return noiDung; }
    public double getSoTien() { return soTien; }
    public boolean isLaKhoanChi() { return laKhoanChi; }

    @Override
    public String toString() {
        String loai = laKhoanChi ? "[- Chi]" : "[+ Thu]";
        return String.format("%s %s | %s: %,.0f VNĐ", loai, ngay, noiDung, soTien);
    }
}