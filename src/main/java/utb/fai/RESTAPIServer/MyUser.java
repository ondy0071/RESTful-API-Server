package utb.fai.RESTAPIServer;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class MyUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String phoneNumber;

    public MyUser() {
    }

    public MyUser(String name, String email, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public boolean isUserDataValid() {
        if (name == null || name.trim().isEmpty()) {         // Kontrola jmena (nesmi byt prazdne)
            return false;
        }

        if (email == null || email.trim().isEmpty()) {      // Kontrola emailu
            return false;
        }
        String upravenyEmail = email.trim();
        if (upravenyEmail.contains(" ")) {
            return false;
        }
        int poziceZavinace = upravenyEmail.indexOf('@');
        int poziceTecky = upravenyEmail.lastIndexOf('.');
        if (poziceZavinace <= 0 || poziceTecky <= poziceZavinace + 1 || poziceTecky >= upravenyEmail.length() - 1) {
            return false;
        }

        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {      // Kontrola telefonu
            return false;
        }
        String upravenyTelefon = phoneNumber.trim();
        if (!upravenyTelefon.startsWith("+") || upravenyTelefon.length() < 10 || upravenyTelefon.length() > 16) {
            return false;
        }
        for (int i = 1; i < upravenyTelefon.length(); i++) {
            char znak = upravenyTelefon.charAt(i);
            if (!Character.isDigit(znak)) {
                return false;
            }
        }

        return true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}