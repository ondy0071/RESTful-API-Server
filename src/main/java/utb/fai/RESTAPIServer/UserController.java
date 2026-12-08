package utb.fai.RESTAPIServer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<MyUser>> getAllUsers() {
        List<MyUser> uzivatele = userRepository.findAll();
        return ResponseEntity.ok(uzivatele);
    }

    @GetMapping("/search")
    public ResponseEntity<List<MyUser>> searchUsers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phoneNumber) {

        List<MyUser> vsichniUzivatele = userRepository.findAll();
        List<MyUser> vysledek = new ArrayList<>();

        for (MyUser uzivatel : vsichniUzivatele) {
            boolean sedi = true;

            if (name != null && !name.isEmpty()) {
                if (uzivatel.getName() == null || !uzivatel.getName().toLowerCase().contains(name.toLowerCase())) {
                    sedi = false;
                }
            }

            if (email != null && !email.isEmpty()) {
                if (uzivatel.getEmail() == null || !uzivatel.getEmail().toLowerCase().contains(email.toLowerCase())) {
                    sedi = false;
                }
            }

            if (phoneNumber != null && !phoneNumber.isEmpty()) {
                if (uzivatel.getPhoneNumber() == null || !uzivatel.getPhoneNumber().contains(phoneNumber)) {
                    sedi = false;
                }
            }

            if (sedi) {
                vysledek.add(uzivatel);
            }
        }

        return ResponseEntity.ok(vysledek);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MyUser> getUserById(@PathVariable Long id) {
        Optional<MyUser> nalezeny = userRepository.findById(id);
        if (nalezeny.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(nalezeny.get());
    }

    @PostMapping
    public ResponseEntity<MyUser> createUser(@RequestBody MyUser novyUzivatel) {
        if (novyUzivatel == null || !novyUzivatel.isUserDataValid()) {
            return ResponseEntity.badRequest().build();
        }

        novyUzivatel.setId(null);
        novyUzivatel.setName(novyUzivatel.getName().trim());
        novyUzivatel.setEmail(novyUzivatel.getEmail().trim());
        novyUzivatel.setPhoneNumber(novyUzivatel.getPhoneNumber().trim());

        MyUser ulozenyUzivatel = userRepository.save(novyUzivatel);
        return ResponseEntity.status(HttpStatus.CREATED).body(ulozenyUzivatel);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MyUser> updateUser(@PathVariable Long id, @RequestBody MyUser upravenyUzivatel) {
        if (id == null || id <= 0) {
            return ResponseEntity.badRequest().build();
        }

        Optional<MyUser> puvodniOpt = userRepository.findById(id);
        if (puvodniOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        if (upravenyUzivatel == null || !upravenyUzivatel.isUserDataValid()) {
            return ResponseEntity.badRequest().build();
        }

        MyUser puvodni = puvodniOpt.get();
        puvodni.setName(upravenyUzivatel.getName().trim());
        puvodni.setEmail(upravenyUzivatel.getEmail().trim());
        puvodni.setPhoneNumber(upravenyUzivatel.getPhoneNumber().trim());

        MyUser ulozeny = userRepository.save(puvodni);
        return ResponseEntity.ok(ulozeny);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MyUser> deleteUser(@PathVariable Long id) {
        if (id == null || id <= 0) {
            return ResponseEntity.badRequest().build();
        }

        Optional<MyUser> puvodniOpt = userRepository.findById(id);
        if (puvodniOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        MyUser keSmazani = puvodniOpt.get();
        userRepository.delete(keSmazani);
        return ResponseEntity.ok(keSmazani);
    }

    @DeleteMapping
    public ResponseEntity<List<MyUser>> deleteAllUsers() {
        userRepository.deleteAll();
        return ResponseEntity.ok(new ArrayList<>());
    }
}