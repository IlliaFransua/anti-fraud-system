package antifraud.user;

import antifraud.user.dto.AccessRequest;
import antifraud.user.dto.RoleRequest;
import antifraud.user.dto.UserRequest;
import antifraud.user.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    @PostMapping("/api/auth/user")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody @Valid UserRequest request) {
        return service.register(request);
    }

    @GetMapping("/api/auth/list")
    public List<UserResponse> findAll() {
        return service.findAll();
    }

    @PutMapping("/api/auth/role")
    public UserResponse update(@RequestBody @Valid RoleRequest request) {
        return service.update(request);
    }

    @PutMapping("/api/auth/access")
    public Map<String, String> update(@RequestBody @Valid AccessRequest request) {
        service.update(request);
        boolean locked = AccessRequest.Operation.LOCK == request.operation();
        String status = "User %s %s!".formatted(request.username(), locked ? "locked" : "unlocked");
        return Map.of("status", status);
    }

    @DeleteMapping("/api/auth/user/{username}")
    public Map<String, String> delete(@PathVariable String username) {
        service.delete(username);
        return Map.of("username", username, "status", "Deleted successfully!");
    }
}
