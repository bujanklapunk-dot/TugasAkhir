package Contract;

import Model.TransaksiSewa;

public interface Pembayaran {
    boolean prosesBayar(double nominal);
    String cetakStruk(TransaksiSewa transaksi);
}
