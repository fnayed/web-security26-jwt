package chnu.edu.websecurity26.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Set;

import static chnu.edu.websecurity26.user.Permission.ITEM_DELETE;
import static chnu.edu.websecurity26.user.Permission.ITEM_READ;
import static chnu.edu.websecurity26.user.Permission.ITEM_WRITE;
import static chnu.edu.websecurity26.user.Permission.USER_MANAGE;

@Getter
@RequiredArgsConstructor
public enum Role {

    USER(Set.of(ITEM_READ)),
    ADMIN(Set.of(ITEM_READ, ITEM_WRITE)),
    SUPERADMIN(Set.of(ITEM_READ, ITEM_WRITE, ITEM_DELETE, USER_MANAGE));

    private final Set<Permission> permissions;

    public List<SimpleGrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> authorities = permissions.stream()
                .map(permission -> new SimpleGrantedAuthority(permission.getPermission()))
                .collect(java.util.stream.Collectors.toList());
        authorities.add(new SimpleGrantedAuthority("ROLE_" + name()));
        return authorities;
    }
}
