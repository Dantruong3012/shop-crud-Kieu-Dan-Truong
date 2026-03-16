package com.dantruong.shopcrud.controller;

import com.dantruong.shopcrud.constant.ApplicationConstants;
import com.dantruong.shopcrud.dto.LoginRequest;
import com.dantruong.shopcrud.dto.MessageResponse;
import com.dantruong.shopcrud.dto.RegisterRequest;
import com.dantruong.shopcrud.entity.Cart;
import com.dantruong.shopcrud.entity.User;
import com.dantruong.shopcrud.repository.UserRepository;
import com.dantruong.shopcrud.service.authentication.RegisterUser;
import com.dantruong.shopcrud.service.crud.CrudService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class ProjectController {
    private final UserRepository userRepository;
    private final RegisterUser registerUser;
    private final AuthenticationManager authenticationManager;
    private final Environment evn;
    private final CrudService crudService;

    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@RequestBody RegisterRequest registerRequest){
        try {
            registerUser.register(registerRequest);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new MessageResponse("Created user successfully!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<MessageResponse> login(@RequestBody LoginRequest loginRequest){
        String jwt = "";
        Authentication unAuthentication = UsernamePasswordAuthenticationToken.unauthenticated(loginRequest.getUserName(), loginRequest.getPwd());
        Authentication authenticated = authenticationManager.authenticate(unAuthentication);
        if (authenticated != null && authenticated.isAuthenticated()){
            if (evn != null){
                String secret = evn.getProperty(ApplicationConstants.JWT_SECRET_KEY, ApplicationConstants.JWT_SECRET_DEFAULT_VALUE);
                SecretKey secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
                jwt = Jwts.builder().setIssuer("Shop-crud")
                        .setSubject("JWT TOKEN")
                        .claim("username", authenticated.getName())
                        .claim("authorities", authenticated.getAuthorities()
                                .stream().map(GrantedAuthority::getAuthority).collect(Collectors.joining(",")))
                        .setIssuedAt(new Date())
                        .setExpiration(new Date((new Date()).getTime() + 30000000))
                        .signWith(secretKey).compact();
            }

        }
        return ResponseEntity.status(HttpStatus.OK)
                .header(ApplicationConstants.JWT_HEADER, jwt)
                .body(new MessageResponse("Login successfully"));
    }

    @PostMapping("/cart/my-cart")
    public ResponseEntity<MessageResponse> addToMyCart(Authentication authentication, @RequestBody Cart cart) {
        try {
            String username = authentication.getName();
            User user = userRepository.findUserByUserName(username).orElseThrow(()-> new IllegalArgumentException("can't find user"));
            crudService.addCart(user.getId(), cart);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new MessageResponse("Thêm vào giỏ hàng thành công!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/cart/my-cart")
    public ResponseEntity<?> getMyCart(Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userRepository.findUserByUserName(username).orElseThrow(()-> new IllegalArgumentException("can't find user"));
            List<Cart> myCarts = crudService.getUserCart(user.getId());
            return ResponseEntity.ok(myCarts);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/cart/{cartId}")
    public ResponseEntity<MessageResponse> editCart(@PathVariable Integer cartId, @RequestBody Cart cart) {
        try {
            crudService.editCart(cartId, cart);
            return ResponseEntity.ok(new MessageResponse("Cập nhật giỏ hàng thành công!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/cart/{cartId}")
    public ResponseEntity<MessageResponse> deleteCart(@PathVariable Integer cartId) {
        try {
            crudService.deleteCart(cartId);
            return ResponseEntity.ok(new MessageResponse("Đã xóa sản phẩm khỏi giỏ hàng!"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse(e.getMessage()));
        }
    }
}