import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static final String FILE_NAME = "dulieu_chitieu.txt";
    private static ArrayList<GiaoDich> danhSachGiaoDich = new ArrayList<>();
    private static final double HAN_MUC_CHI = 2000000; // Hạn mức cảnh báo: 2 triệu VNĐ

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        docDuLieuTuFile(); // Tự động tải dữ liệu cũ khi mở app

        while (true) {
            System.out.println("\n===== HỆ THỐNG QUẢN LÝ CHI TIÊU CÁ NHÂN =====");
            System.out.println("1. Thêm khoản THU nhập");
            System.out.println("2. Thêm khoản CHI tiêu");
            System.out.println("3. Xem lịch sử giao dịch & Số dư hiện tại");
            System.out.println("4. Thoát & Lưu dữ liệu");
            System.out.print("Chọn chức năng (1-4): ");

            int luaChon = 0;
            try {
                luaChon = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println(">> Lỗi: Vui lòng nhập số từ 1 đến 4!");
                continue;
            }

            switch (luaChon) {
                case 1:
                    themGiaoDich(scanner, false);
                    break;
                case 2:
                    themGiaoDich(scanner, true);
                    break;
                case 3:
                    hienThiDanhSach();
                    break;
                case 4:
                    ghiDuLieuVaoFile();
                    System.out.println("Dữ liệu đã được lưu an toàn. Tạm biệt!");
                    System.exit(0);
                default:
                    System.out.println("Chức năng không hợp lệ, vui lòng chọn lại.");
            }
        }
    }

    // Hàm thêm giao dịch chung cho cả Thu và Chi
    private static void themGiaoDich(Scanner scanner, boolean laKhoanChi) {
        System.out.print("Nhập ngày (định dạng DD/MM): ");
        String ngay = scanner.nextLine();
        System.out.print("Nhập nội dung/lý do: ");
        String noiDung = scanner.nextLine();

        double soTien = 0;
        // Bắt lỗi Exception nếu người dùng nhập chữ thay vì nhập số
        while (true) {
            try {
                System.out.print("Nhập số tiền (VNĐ): ");
                soTien = Double.parseDouble(scanner.nextLine());
                if (soTien <= 0) {
                    System.out.println("Số tiền phải lớn hơn 0!");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println(">> Lỗi: Vui lòng nhập số tiền hợp lệ bằng số!");
            }
        }

        // Kiểm tra hạn mức nếu đó là khoản chi
        if (laKhoanChi && soTien > HAN_MUC_CHI) {
            System.out.println("\n⚠️ [CẢNH BÁO]: Khoản chi này vượt quá hạn mức quy định (" + String.format("%,.0f", HAN_MUC_CHI) + " VNĐ)!");
            System.out.print("Bạn có chắc chắn muốn tiếp tục? (Y/N): ");
            String xacNhan = scanner.nextLine();
            if (!xacNhan.equalsIgnoreCase("Y")) {
                System.out.println("Đã hủy bỏ khoản chi.");
                return;
            }
        }

        GiaoDich gd = new GiaoDich(ngay, noiDung, soTien, laKhoanChi);
        danhSachGiaoDich.add(gd);
        System.out.println(">> Thêm giao dịch thành công!");
    }

    // Hàm tính toán số dư và hiển thị lịch sử
    private static void hienThiDanhSach() {
        if (danhSachGiaoDich.isEmpty()) {
            System.out.println("Chưa có giao dịch nào được ghi nhận.");
            return;
        }

        double tongThu = 0;
        double tongChi = 0;

        System.out.println("\n--- LỊCH SỬ GIAO DỊCH ---");
        for (GiaoDich gd : danhSachGiaoDich) {
            System.out.println(gd);
            if (gd.isLaKhoanChi()) {
                tongChi += gd.getSoTien();
            } else {
                tongThu += gd.getSoTien();
            }
        }

        double soDu = tongThu - tongChi;
        System.out.println("-------------------------");
        System.out.printf("Tổng Thu: %,.0f VNĐ\n", tongThu);
        System.out.printf("Tổng Chi: %,.0f VNĐ\n", tongChi);
        System.out.printf("==> SỐ DƯ HIỆN TẠI: %,.0f VNĐ\n", soDu);
        if (soDu < 0) {
            System.out.println("⚠️ Cảnh báo: Tài khoản của bạn đang bị âm tiền!");
        }
    }

    // File Handling: Ghi dữ liệu dạng Object xuống file text
    private static void ghiDuLieuVaoFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(danhSachGiaoDich);
        } catch (IOException e) {
            System.out.println("Lỗi khi lưu dữ liệu: " + e.getMessage());
        }
    }

    // File Handling: Đọc dữ liệu lên khi khởi động app
    @SuppressWarnings("unchecked")
    private static void docDuLieuTuFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return; // Nếu file chưa tồn tại thì bỏ qua

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            danhSachGiaoDich = (ArrayList<GiaoDich>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Lỗi khi tải dữ liệu cũ: " + e.getMessage());
        }
    }
}
