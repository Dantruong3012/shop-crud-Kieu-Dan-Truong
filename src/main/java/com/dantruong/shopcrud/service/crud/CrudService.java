package com.dantruong.shopcrud.service.crud;

import com.dantruong.shopcrud.entity.Cart;
import com.dantruong.shopcrud.entity.User;
import com.dantruong.shopcrud.repository.CartRepository;
import com.dantruong.shopcrud.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CrudService {
    private final CartRepository cartRepository;
    private final UserRepository userRepository;

    @Transactional
    public void addCart(Integer userId, Cart cart){
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        cart.setUser(user);
        cartRepository.save(cart);
    }

    @Transactional
    public void deleteCart(Integer cartId){
        Cart cartToDelete = cartRepository.findCartById(cartId);
        if (cartToDelete == null){
            throw new IllegalArgumentException("Not found item with the id given");
        }
        cartRepository.delete(cartToDelete);
    }

    @Transactional
    public void editCart(Integer cartId, Cart cart) {
        Cart cartToUpdate = cartRepository.findCartById(cartId);
        if (cartToUpdate == null) {
            throw new IllegalArgumentException("Not found item with the id given");
        }
        cartToUpdate.setQty(cart.getQty());
        cartToUpdate.setProductName(cart.getProductName());
        cartToUpdate.setProductPrice(cart.getProductPrice());
    }

    public List<Cart> getUserCart(Integer userId){
        return cartRepository.findCartsByUserId(userId);
    }
}