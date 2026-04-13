import java.util.*;
// abstract class
abstract class Member {
    private String id;
    private String nama;
    private int saldo;

    public Member (String id, String nama, int saldo){
        this.id = id;
        this.nama = nama;
        this.saldo = saldo;
    }

    public Member (String id, String nama){
        this.id = id;
        this.nama = nama;
    }

    public void topUpSaldo (int jumlah){
        this.saldo += jumlah;
    }

    public int getSaldo(){
        return saldo;
    }

    public String getNama(){
        return nama;
    }

    public String getId(){
        return id;
    }

    public abstract String getTipe();

    public String getInfo(){
        return id + " | " + nama +  " | " + getTipe() +  " | saldo: " + saldo; 
    }

    public void potonganSaldo(int jumlah){
        this.saldo -= jumlah;
    }

    public abstract int hitungPembayaran(int hargaDasar, int sesi);


}

class Reguler extends Member {
    public Reguler (String id, String nama){
        super(id, nama);
    }

    public int hitungPembayaran(int harga, int sesi){
        int hargaDasar = harga * sesi;
        double diskonSesi = (sesi>5) ? (0.1 * hargaDasar) : 0;  

        int subtotal = (int) (hargaDasar - Math.floor(diskonSesi));
        int pajak = (int) Math.floor(0.05*subtotal);

        return subtotal + pajak;
    }

    public String getTipe(){
        return "Reguler";
    }
}

class VIP extends Member {
    public VIP(String id, String nama){
        super(id, nama);
    }

    public int hitungPembayaran(int harga, int sesi){
        int hargaDasar = harga * sesi;
        double diskonSesi = (sesi > 5) ? (0.1 * hargaDasar) : 0;
        double diskonVIP = 0.15 * hargaDasar;

        int subtotal = (int) (hargaDasar - Math.floor(diskonSesi) - Math.floor(diskonVIP));
        if (subtotal < 0) subtotal = 0;

        int pajak = (int) Math.floor(0.05 * subtotal);

        return subtotal + pajak;
    }

    public String getTipe(){
        return"VIP";
    }
}

class GymSystem {
    private List<Member> members = new ArrayList<>();

    public Member findMember(String id){
        for (Member m : members) {
            if (m.getId().equals(id)) return m;
        }
        return null;
    }

    public void addMember(String tipe, String id, String nama){
        if(findMember(id) != null){
            System.out.println("Member sudah terdaftar");
            return;
        }
        Member newMember = tipe.equalsIgnoreCase("REGULER") ? new Reguler(id, nama) : new VIP(id, nama);
        members.add(newMember);
        System.out.println(tipe + " " + id + " berhasil ditambahkan");
    }

    public void topUp(String id, int jumlah){
        Member m = findMember(id);
        if (m == null){
            System.out.println("Member tidak ditemukan");
        } else {
            m.topUpSaldo(jumlah);
            System.out.println("Saldo " + id + ": " + m.getSaldo());
        }
    }

    public void buy(String id, String layanan, int sesi){
        Member m = findMember(id);
        if ( m == null ){
            System.out.println("Member tidak ditemukan");
            return;
        }

        int hargaLayanan = 0;
        switch (layanan.toLowerCase()){
            case "cardio" : hargaLayanan = 20000; break;
            case "yoga" : hargaLayanan = 25000; break;
            case "personal_training" : hargaLayanan = 40000; break;
            default:
                System.out.println("Layanan tidak valid");
                return;
        }

        int totalBayar = m.hitungPembayaran(hargaLayanan, sesi);
        if (m.getSaldo() < totalBayar){
            System.out.println("Saldo " + id + " tidak cukup");
        } else {
            m.potonganSaldo(totalBayar);
            System.out.println("Total bayar " + id + ": " + totalBayar);
            System.out.println("Saldo " + id + ": " + m.getSaldo());
        }
    }

    public void check(String id) {
        Member m = findMember(id);
        if (m == null) {
            System.out.println("Member tidak ditemukan");
        } else {
            System.out.println(m.getInfo());
        }
    }

    public void count(){
        System.out.println("Total member: " + members.size());
    }
}

public class Main {
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        GymSystem gym = new GymSystem();

        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();
        sc.nextLine();

        for (int i = 0; i < n; i++){
            String line = sc.nextLine();
            String[] parts = line.split(" ");
            String command = parts[0].toUpperCase();

            switch (command){
                case "ADD":
                    gym.addMember(parts[1], parts[2], parts[3]);
                    break;
                case "TOPUP":
                    gym.topUp(parts[1], Integer.parseInt(parts[2]));
                    break;
                case "BUY":
                    gym.buy(parts[1], parts[2], Integer.parseInt(parts[3]));
                    break;
                case "CHECK":
                    gym.check(parts[1]);
                    break;
                case "COUNT":
                    gym.count();
                    break;
            }
        }
        sc.close();
    }
}