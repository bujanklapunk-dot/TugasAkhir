package Model;

public class Pelanggan {
    private String idPelanggan;
    private String nama;
    private String noKTP;
    private String noTelepon;

    public Pelanggan(String nama, String noKTP, String noTelepon) {
        this.idPelanggan = "PLG-" + (System.currentTimeMillis() % 1000000);
        this.nama = nama;
        setNoKTP(noKTP);
        setNoTelepon(noTelepon);
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoKTP() {
        return noKTP;
    }

    public void setNoKTP(String noKTP) {
        if (noKTP == null || noKTP.trim().length() < 16) {
            throw new IllegalArgumentException("Nomor KTP minimal harus 16 digit.");
        }
        this.noKTP = noKTP.trim();
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        if (noTelepon == null || noTelepon.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor telepon tidak boleh kosong.");
        }
        this.noTelepon = noTelepon.trim();
    }
}
