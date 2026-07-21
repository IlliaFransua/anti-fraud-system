package antifraud.user;

import antifraud.user.dto.AccessRequest;
import antifraud.user.dto.RoleRequest;
import antifraud.user.dto.UserRequest;
import antifraud.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;

    private final PasswordEncoder passwordEncoder;

    private final UserMapper mapper;

    @Transactional
    public UserResponse register(UserRequest request) {
        if (repository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        User user = mapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.password()));
        User.Role role = repository.count() == 0
                ? User.Role.ADMINISTRATOR
                : User.Role.MERCHANT;
        user.setRole(role);
        user.setLocked(role != User.Role.ADMINISTRATOR);
        repository.save(user);
        return mapper.toResponse(user);
    }

    public List<UserResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public UserResponse update(RoleRequest request) {
        User user = findByUsername(request.username());

        User.Role newRole;
        try {
            newRole = User.Role.valueOf(request.role());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        if (newRole != User.Role.MERCHANT && newRole != User.Role.SUPPORT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (user.getRole() == newRole) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        user.setRole(newRole);
        return mapper.toResponse(user);
    }

    @Transactional
    public void update(AccessRequest request) {
        User user = findByUsername(request.username());
        if (user.getRole() == User.Role.ADMINISTRATOR) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        boolean locked = AccessRequest.Operation.LOCK == request.operation();
        user.setLocked(locked);
    }

    @Transactional
    public void delete(String username) {
        User user = findByUsername(username);
        repository.delete(user);
    }

    private User findByUsername(String username) {
        return repository.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
