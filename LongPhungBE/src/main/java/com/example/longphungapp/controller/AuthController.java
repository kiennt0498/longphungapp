package com.example.longphungapp.controller;

import com.example.longphungapp.dto.AuthDto;
import com.example.longphungapp.entity.NhanVien;
import com.example.longphungapp.jwt.JwtService;
import com.example.longphungapp.repository.NhanVienRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final NhanVienRepository nhanVienRepository;
    private final JwtService jwtService;

//    @PostMapping("/login")
//    public ResponseEntity<?> login(@RequestBody AuthDto dto, HttpServletRequest request) {
//        try {
//            Authentication authentication = authenticationManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
//            );
//
//            SecurityContext context = SecurityContextHolder.createEmptyContext();
//            context.setAuthentication(authentication);
//            SecurityContextHolder.setContext(context);
//
//            HttpSession session = request.getSession(true);
//            session.setAttribute("SPRING_SECURITY_CONTEXT", context);
//
//            request.changeSessionId(); // chống session fixation
//
//            NhanVien nhanVien = nhanVienRepository.findByTaiKhoan_Sdt(dto.getUsername());
//            if (nhanVien == null) {
//                return ResponseEntity.status(404).body("Không tìm thấy nhân viên");
//            }
//
//            return ResponseEntity.ok(buildUserResponse(nhanVien));
//
//        } catch (AuthenticationException e) {
//            return ResponseEntity.status(401).body("Sai thông tin đăng nhập");
//        }
//    }
//
//    @GetMapping("/me")
//    public ResponseEntity<?> me() {
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//
//        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
//            String username = auth.getName();
//            NhanVien nhanVien = nhanVienRepository.findByTaiKhoan_Sdt(username);
//
//            if (nhanVien == null) {
//                return ResponseEntity.status(404).body("Không tìm thấy nhân viên");
//            }
//
//            return ResponseEntity.ok(buildUserResponse(nhanVien));
//        }
//        return ResponseEntity.status(401).body("Chưa đăng nhập");
//    }
//        @PostMapping("/logout")
//        public ResponseEntity<String> logout(HttpServletRequest request, HttpServletResponse response) {
//            HttpSession session = request.getSession(false);
//            if (session != null) {
//                session.invalidate();
//            }
//
//            return ResponseEntity.ok()
//                    .header("Set-Cookie", "JSESSIONID=; Path=/; Max-Age=0; HttpOnly; SameSite=None")
//                    .body("Đăng xuất thành công");
//        }


    // auth jwt

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthDto dto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
            );

            String token = jwtService.generateToken(dto.getUsername());

            NhanVien nhanVien = nhanVienRepository.findByTaiKhoan_Sdt(dto.getUsername());
            if (nhanVien == null) {
                return ResponseEntity.status(404).body("Không tìm thấy nhân viên");
            }

            Map<String, Object> res = buildUserResponse(nhanVien);
            res.put("token", token);

            return ResponseEntity.ok(res);

        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body("Sai thông tin đăng nhập");
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("Chưa đăng nhập");
        }

        String username = authentication.getName();

        NhanVien nhanVien = nhanVienRepository.findByTaiKhoan_Sdt(username);
        return ResponseEntity.ok(buildUserResponse(nhanVien));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        return ResponseEntity.ok("Logout thành công (client tự xoá token)");
    }



    private Map<String, Object> buildUserResponse(NhanVien nhanVien) {
        Map<String, Object> res = new HashMap<>();
        res.put("username", nhanVien.getTaiKhoan().getSdt());
        res.put("name", nhanVien.getHoTen());
        res.put("maNV", nhanVien.getId());
        res.put("chucVu", nhanVien.getChucVu() != null ? nhanVien.getChucVu().getId() : null);
        res.put("xuong", nhanVien.getXuong() != null ? nhanVien.getXuong().getId() : null);
        res.put("khu", nhanVien.getKhu() != null ? nhanVien.getKhu().getId() : null);
        res.put("boPhan", nhanVien.getBoPhan() != null ? nhanVien.getBoPhan().getId() : null);
        return res;
    }
}
