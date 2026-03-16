package com.dantruong.shopcrud.repository;

import com.dantruong.shopcrud.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Integer> {
    List<Cart> findCartsByUserId(Integer userId);
    Cart findCartById(Integer id);
}
