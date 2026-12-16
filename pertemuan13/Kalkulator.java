package pertemuan13;

import java.awt.Color;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextField;

class FramePenjumlahan extends JFrame implements ActionListener{
    JTextField tfHitung = new JTextField(); 
    JTextField tfHasil = new JTextField();
    
    String[] namaTombol = {
        "sin", "cos", "tan", "log", "ln",
        "akar", "x^2", "x^y", "n!", "|x|",
        "pi", "e", "(", ")", "mod",
        "7", "8", "9", "DEL", "C",
        "4", "5", "6", "*", "/",
        "1", "2", "3", "+", "-",
        "0", ".", "1/x", "="
    };
    
    public FramePenjumlahan(){
        setSize(400, 600); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setTitle("Kalkulator scientific");
        getContentPane().setBackground(Color.pink);
        setLayout(null);
        
        //inputan hitungan
        buatInput("Hitungan", tfHitung, 10);
        tfHitung.setActionCommand("=");
        tfHitung.addActionListener(this);
  
        buatInput("Hasil", tfHasil, 50);
        tfHasil.setEditable(false);
     
        for(int i = 0; i < namaTombol.length; i++){
            JButton btn = new JButton(namaTombol[i]);
            int x = 10 + (i % 5) * 73;
            int y = 100 + (i / 5) * 65;
            int lebar = namaTombol[i].equals("=") ? 143 : 70; 
            btn.setBounds(x, y, lebar, 60);
            btn.setMargin(new Insets(0, 0, 0, 0));
            btn.addActionListener(this);
            add(btn);
        }
        
        setVisible(true);
    }
    
    void buatInput(String teks, JTextField tf, int y){
        JLabel label = new JLabel(teks);
        label.setBounds(10, y, 70, 30);
        add(label);
        
        tf.setBounds(80, y, 292, 30);
        add(tf);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String tombol = e.getActionCommand();
        String isi = tfHitung.getText();
        
        switch(tombol){
            case "=": hitung(); break;
            case "C":
                tfHitung.setText("");
                tfHasil.setText("");
                break;
            case "DEL":
                if(!isi.isEmpty()){
                    tfHitung.setText(isi.substring(0, isi.length() - 1));
                }
                break;
            case "sin": case "cos": case "tan":
            case "log": case "ln": case "akar":
                tfHitung.setText(isi + tombol + "(");
                break;
            case "|x|": tfHitung.setText(isi + "abs("); break;
            case "x^2": tfHitung.setText(isi + "^2"); break;
            case "x^y": tfHitung.setText(isi + "^"); break;
            case "n!": tfHitung.setText(isi + "!"); break;
            case "1/x": tfHitung.setText(isi + "1/("); break;
            default: tfHitung.setText(isi + tombol);  //angka dan operator
        }
    }
    
    void hitung(){
        try{
            double hasil = new Penghitung(tfHitung.getText()).hitung();
            
            if(Double.isNaN(hasil) || Double.isInfinite(hasil)){
                tfHasil.setText("Error");
            } else if(hasil == Math.floor(hasil) && Math.abs(hasil) < 1e15){
                tfHasil.setText(Long.toString((long) hasil));  //tanpa .0
            } else {
                tfHasil.setText(Double.toString(hasil));
            }
        } catch(IllegalArgumentException ex){
            tfHasil.setText("Penulisan salah");
        } catch(ArithmeticException ex){
            tfHasil.setText(ex.getMessage());
        }
    }
}

class Penghitung {
    String teks;
    int posisi = 0;
    
    Penghitung(String input){
        teks = input.replace(" ", "").replace(",", ".");
    }
    
    double hitung(){
        double hasil = tambahKurang();
        if(posisi < teks.length()){
            throw new IllegalArgumentException();  
        }
        return hasil;
    }
    
    boolean ambil(String kata){
        if(teks.startsWith(kata, posisi)){
            posisi += kata.length();
            return true;
        }
        return false;
    }

    double tambahKurang(){
        double hasil = kaliBagi();
        while(true){
            if(ambil("+")) hasil += kaliBagi();
            else if(ambil("-")) hasil -= kaliBagi();
            else return hasil;
        }
    }
    
    double kaliBagi(){
        double hasil = tanda();
        while(true){
            if(ambil("*")) hasil *= tanda();
            else if(ambil("/")) hasil /= cekNol(tanda());
            else if(ambil("mod")) hasil %= cekNol(tanda());
            else return hasil;
        }
    }
    
    double cekNol(double x){
        if(x == 0) throw new ArithmeticException("Tidak bisa dibagi 0");
        return x;
    }
    
    double tanda(){
        if(ambil("-")) return -tanda();
        return pangkat();
    }
    
    double pangkat(){
        double hasil = nilai();
        while(ambil("!")) hasil = faktorial(hasil);
        if(ambil("^")) hasil = Math.pow(hasil, tanda());
        return hasil;
    }
    
    double nilai(){
        if(ambil("(")) return isiKurung();
        if(ambil("pi")) return Math.PI;
        if(ambil("e")) return Math.E;
        //sin, cos, tan memakai derajat
        if(ambil("sin(")) return bulatkan(Math.sin(Math.toRadians(isiKurung())));
        if(ambil("cos(")) return bulatkan(Math.cos(Math.toRadians(isiKurung())));
        if(ambil("tan(")){
            double sudut = Math.toRadians(isiKurung());
            if(bulatkan(Math.cos(sudut)) == 0){
                throw new ArithmeticException("Tidak terdefinisi");
            }
            return bulatkan(Math.tan(sudut));
        }
        if(ambil("log(")) return Math.log10(isiKurung());
        if(ambil("ln(")) return Math.log(isiKurung());
        if(ambil("akar(")) return Math.sqrt(isiKurung());
        if(ambil("abs(")) return Math.abs(isiKurung());
        
        int awal = posisi;
        while(posisi < teks.length() 
                && (Character.isDigit(teks.charAt(posisi)) || teks.charAt(posisi) == '.')){
            posisi++;
        }
        return Double.parseDouble(teks.substring(awal, posisi));
    }
    
    double isiKurung(){
        double hasil = tambahKurang();
        if(!ambil(")")) throw new IllegalArgumentException(); 
        return hasil;
    }
    
    double bulatkan(double x){
        return Math.round(x * 1e10) / 1e10;
    }
    
    double faktorial(double n){
        if(n < 0 || n > 170 || n != Math.floor(n)){
            throw new ArithmeticException("Faktorial tidak valid");
        }
        double hasil = 1;
        for(int i = 2; i <= n; i++) hasil *= i;
        return hasil;
    }
}

public class Kalkulator{
    public static void main(String[] args) {
        new FramePenjumlahan();
    }
}