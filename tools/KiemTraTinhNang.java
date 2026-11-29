import dao.DanhMucDAO;
import dao.NhanVienDAO;
import dao.TaiKhoanDAO;
import model.ChucVu;
import model.NhanVien;
import model.PhongBan;
import model.TaiKhoan;
import util.KetNoiCSDL;
import view.BangLuongPanel;
import view.NhanVienFormDialog;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Kiem thu 2 tinh nang vua sua: gioi han phong ban khi them NV va tu dong chot luong thang da qua. */
public class KiemTraTinhNang {

    private static final NhanVienDAO NHAN_VIEN_DAO = new NhanVienDAO();
    private static final TaiKhoanDAO TAI_KHOAN_DAO = new TaiKhoanDAO();
    private static int soDat = 0;
    private static int soHong = 0;

    public static void main(String[] args) throws Exception {
        xoaBangLuong();

        TaiKhoan giamDoc = TAI_KHOAN_DAO.dangNhap("gd.quan", "123456");
        TaiKhoan quanLy = TAI_KHOAN_DAO.dangNhap("thoai.bq", "123456");
        TaiKhoan nhanVien = TAI_KHOAN_DAO.dangNhap("nva", "123456");

        // ---------- TEST 1: nhan vien mo thang 10 -> chi tu chot 1 dong
        BangLuongPanel pnNhanVien = taoPanel(nhanVien, 10, 2026);
        kiemTra("nhan vien mo thang 10: BANGLUONG = 1 dong", demBangLuong() == 1, "so dong=" + demBangLuong());
        kiemTra("nhan vien thay 'Da chot'", chuTrangThai(pnNhanVien).contains("Đã chốt"),
                chuTrangThai(pnNhanVien));

        // ---------- TEST 2: giam doc mo thang 10 -> tu chot phan con thieu
        BangLuongPanel pnGiamDoc = taoPanel(giamDoc, 10, 2026);
        int tongThang10 = demBangLuong();
        kiemTra("giam doc mo thang 10: BANGLUONG = 21 dong (khong gom NV026 vao lam 29/11)",
                tongThang10 == 21, "so dong=" + tongThang10);
        kiemTra("giam doc thay trang thai 'Da chot'", chuTrangThai(pnGiamDoc).contains("Đã chốt"),
                chuTrangThai(pnGiamDoc));
        kiemTra("giam doc thay ghi chu tu dong chot", chuThongBao(pnGiamDoc).contains("tự động"),
                chuThongBao(pnGiamDoc));
        kiemTra("nut Huy chot bi khoa voi thang da qua", !nut(pnGiamDoc, "btnHuyChot").isEnabled(),
                "enabled=" + nut(pnGiamDoc, "btnHuyChot").isEnabled());
        kiemTra("nut Chot luong bi khoa khi da chot", !nut(pnGiamDoc, "btnChotLuong").isEnabled(),
                "enabled=" + nut(pnGiamDoc, "btnChotLuong").isEnabled());

        // ---------- TEST 3: quan ly mo thang 10 -> da chot san
        BangLuongPanel pnQuanLy = taoPanel(quanLy, 10, 2026);
        kiemTra("quan ly mo thang 10: thay 'Da chot'", chuTrangThai(pnQuanLy).contains("Đã chốt"),
                chuTrangThai(pnQuanLy));

        // ---------- TEST 4: thang hien tai (11) chua chot
        BangLuongPanel pnThangNay = taoPanel(giamDoc, 11, 2026);
        kiemTra("giam doc mo thang 11: 'Chua chot'", chuTrangThai(pnThangNay).contains("Chưa chốt"),
                chuTrangThai(pnThangNay));
        kiemTra("thang 11: nut Chot luong bat", nut(pnThangNay, "btnChotLuong").isEnabled(),
                "enabled=" + nut(pnThangNay, "btnChotLuong").isEnabled());
        kiemTra("thang 11: nut Huy chot tat (chua chot)", !nut(pnThangNay, "btnHuyChot").isEnabled(),
                "enabled=" + nut(pnThangNay, "btnHuyChot").isEnabled());

        // ---------- TEST 5: ham thangDaQua
        Method thangDaQua = BangLuongPanel.class.getDeclaredMethod("thangDaQua", int.class, int.class);
        thangDaQua.setAccessible(true);
        kiemTra("thangDaQua(10/2026) = true", (Boolean) thangDaQua.invoke(null, 10, 2026), "");
        kiemTra("thangDaQua(11/2026) = false", !((Boolean) thangDaQua.invoke(null, 11, 2026)), "");

        // ---------- TEST 6: form them nhan vien bi gioi han phong ban
        NhanVien nvQuanLy = NHAN_VIEN_DAO.layTheoMa(quanLy.getMaNV());
        List<PhongBan> phongBanCuaToi = new ArrayList<>();
        for (PhongBan phongBan : new DanhMucDAO().layPhongBan()) {
            if (phongBan.getMaPB().equalsIgnoreCase(nvQuanLy.getMaPB())) {
                phongBanCuaToi.add(phongBan);
            }
        }
        List<ChucVu> dsChucVu = new DanhMucDAO().layChucVu();
        String maMoi = NHAN_VIEN_DAO.sinhMaNhanVien();

        NhanVienFormDialog form = taoForm(nvQuanLy, maMoi, phongBanCuaToi, dsChucVu);
        JComboBox<?> cbPhongBan = (JComboBox<?>) lay(form, "cbPhongBan");
        kiemTra("form quan ly: chi 1 phong ban", cbPhongBan.getItemCount() == 1,
                "so item=" + cbPhongBan.getItemCount());
        PhongBan chon = (PhongBan) cbPhongBan.getItemAt(0);
        kiemTra("form quan ly: dung phong ban cua quan ly (" + nvQuanLy.getMaPB() + ")",
                chon.getMaPB().equalsIgnoreCase(nvQuanLy.getMaPB()), "chon=" + chon.getMaPB());
        kiemTra("form quan ly: o phong ban bi khoa", !cbPhongBan.isEnabled(),
                "enabled=" + cbPhongBan.isEnabled());
        SwingUtilities.invokeAndWait(form::dispose);

        // form cua giam doc thi van chon duoc nhieu phong ban
        NhanVien nvGiamDoc = NHAN_VIEN_DAO.layTheoMa(giamDoc.getMaNV());
        NhanVienFormDialog formGd = taoForm(nvGiamDoc, maMoi, new DanhMucDAO().layPhongBan(), dsChucVu);
        JComboBox<?> cbGd = (JComboBox<?>) lay(formGd, "cbPhongBan");
        kiemTra("form giam doc: nhieu hon 1 phong ban", cbGd.getItemCount() > 1,
                "so item=" + cbGd.getItemCount());
        SwingUtilities.invokeAndWait(formGd::dispose);

        System.out.println();
        System.out.println("KET QUA: dat " + soDat + " / hong " + soHong);
        System.exit(soHong == 0 ? 0 : 1);
    }

    private static BangLuongPanel taoPanel(TaiKhoan taiKhoan, int thang, int nam) throws Exception {
        NhanVien nhanVien = NHAN_VIEN_DAO.layTheoMa(taiKhoan.getMaNV());
        final BangLuongPanel[] ketQua = new BangLuongPanel[1];
        SwingUtilities.invokeAndWait(() -> ketQua[0] = new BangLuongPanel(taiKhoan, nhanVien));
        BangLuongPanel panel = ketQua[0];

        JComboBox<?> cbThang = (JComboBox<?>) lay(panel, "cbThang");
        javax.swing.JTextField txtNam = (javax.swing.JTextField) lay(panel, "txtNam");
        Method taiLai = BangLuongPanel.class.getDeclaredMethod("taiLai");
        taiLai.setAccessible(true);
        SwingUtilities.invokeAndWait(() -> {
            cbThang.setSelectedItem(thang);
            txtNam.setText(String.valueOf(nam));
            try {
                taiLai.invoke(panel);
            } catch (Exception loi) {
                throw new RuntimeException(loi);
            }
        });
        Thread.sleep(300);
        return panel;
    }

    private static NhanVienFormDialog taoForm(NhanVien nguoiDangNhap, String maMoi,
            List<PhongBan> dsPhongBan, List<ChucVu> dsChucVu) throws Exception {
        final NhanVienFormDialog[] ketQua = new NhanVienFormDialog[1];
        SwingUtilities.invokeAndWait(() -> ketQua[0] = new NhanVienFormDialog(null,
                NhanVienFormDialog.CheDo.THEM, null, maMoi, nguoiDangNhap, dsPhongBan, dsChucVu));
        return ketQua[0];
    }

    private static Object lay(Object doiTuong, String tenTruong) throws Exception {
        Field truong = doiTuong.getClass().getDeclaredField(tenTruong);
        truong.setAccessible(true);
        return truong.get(doiTuong);
    }

    private static JButton nut(Object panel, String tenTruong) throws Exception {
        return (JButton) lay(panel, tenTruong);
    }

    private static String chuTrangThai(Object panel) throws Exception {
        return ((JLabel) lay(panel, "lblTrangThaiChot")).getText();
    }

    private static String chuThongBao(Object panel) throws Exception {
        return ((JLabel) lay(panel, "lblThongBao")).getText();
    }

    private static int demBangLuong() throws Exception {
        try (Connection c = KetNoiCSDL.ketNoi();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT COUNT(*) FROM BANGLUONG")) {
            r.next();
            return r.getInt(1);
        }
    }

    private static void xoaBangLuong() throws Exception {
        try (Connection c = KetNoiCSDL.ketNoi(); Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM BANGLUONG");
        }
    }

    private static void kiemTra(String ten, boolean dat, String chiTiet) {
        if (dat) {
            soDat++;
            System.out.println("  [DAT ] " + ten);
        } else {
            soHong++;
            System.out.println("  [HONG] " + ten + "  ->  " + chiTiet);
        }
    }
}
