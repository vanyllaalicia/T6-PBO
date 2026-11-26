
public class Patient {
  
    private int id;
    private String nama;
    private String namaPoli;

    public Patient(int id, String nama, String namaPoli) {
        this.id = id;
        this.nama = nama;
        this.namaPoli = namaPoli;
    }

    public Patient(String nama, String namaPoli) {
        this.nama = nama;
        this.namaPoli = namaPoli;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getNamaPoli() {
        return namaPoli;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setNamaPoli(String namaPoli) {
        this.namaPoli = namaPoli;
    }
}
