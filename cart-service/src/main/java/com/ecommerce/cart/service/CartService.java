package com.ecommerce.cart.service;

import com.ecommerce.cart.dto.CartDto;
import com.ecommerce.cart.entity.Cart;
import com.ecommerce.cart.entity.CartItem;
import com.ecommerce.cart.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(Cart.builder().userId(userId).build()));
    }

    public CartDto.CartResponse getCart(Long userId) {
        return CartDto.CartResponse.from(getOrCreateCart(userId));
    }

    @Transactional
    public CartDto.CartResponse addItem(Long userId, CartDto.AddItemRequest req) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().stream()
                .filter(i -> i.getProductId().equals(req.getProductId()))
                .findFirst()
                .ifPresentOrElse(
                        existing -> existing.setQuantity(existing.getQuantity() + req.getQuantity()),
                        () -> cart.getItems().add(CartItem.builder()
                                .cart(cart)
                                .productId(req.getProductId())
                                .productName(req.getProductName())
                                .productImageUrl(req.getProductImageUrl())
                                .price(req.getPrice())
                                .quantity(req.getQuantity())
                                .build())
                );
        return CartDto.CartResponse.from(cartRepository.save(cart));
    }

    @Transactional
    public CartDto.CartResponse updateItem(Long userId, Long itemId, CartDto.UpdateItemRequest req) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));
        if (req.getQuantity() == 0) {
            cart.getItems().remove(item);
        } else {
            item.setQuantity(req.getQuantity());
        }
        return CartDto.CartResponse.from(cartRepository.save(cart));
    }

    @Transactional
    public CartDto.CartResponse removeItem(Long userId, Long itemId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        return CartDto.CartResponse.from(cartRepository.save(cart));
    }

    @Transactional
    public void clearCart(Long userId) {
        cartRepository.findByUserId(userId).ifPresent(cart -> {
            cart.getItems().clear();
            cartRepository.save(cart);
        });
    }
}
