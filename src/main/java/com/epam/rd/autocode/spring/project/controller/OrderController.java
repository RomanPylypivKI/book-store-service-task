package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.dto.filter.OrderFilter;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    @PreAuthorize("hasAuthority('order:read')")
    @GetMapping("cart")
    public String viewCart(Authentication authentication, Model model) {
        OrderDTO cart = orderService.getCart(authentication.getName());
        model.addAttribute("cart", cart);
        return "orders/cart";
    }

    @PreAuthorize("hasAuthority('order:write')")
    @PostMapping("/cart/add")
    public String addToCart(@RequestParam UUID bookId, Authentication authentication) {
        log.info("Add book with id {} to cart", bookId);
        orderService.addBookToCart(authentication.getName(), bookId);
        log.info("Completed");
        return "redirect:/books";
    }

    @PreAuthorize("hasAuthority('order:read')")
    @GetMapping
    public String getOrders(
            @ModelAttribute OrderFilter filter,
            @PageableDefault(size = 10, sort = "orderDate", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication,
            Model model
    ) {
        log.info("Get orders");
        boolean isClient = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_CLIENT"));
        if (isClient) {
            filter.setUserEmail(authentication.getName());
        }
        Page<OrderDTO> orderPage = orderService.getFilteredOrders(filter, pageable);
        model.addAttribute("orderPage", orderPage);
        model.addAttribute("filter", filter);
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("isClient", isClient);
        return "orders/orders";
    }

    @PreAuthorize("hasAuthority('order:delete')")
    @PostMapping("/delete/{id}")
    public String deleteOrder(@PathVariable UUID id) {
        orderService.deleteOrder(id);
        return "redirect:/orders";
    }

    @PreAuthorize("hasAuthority('order:write')")
    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam UUID bookId, Authentication authentication) {
        log.info("Remove a book with id {} from cart", bookId);
        orderService.removeBookFromCart(authentication.getName(), bookId);
        return "redirect:/orders/cart";
    }

    @PostMapping("/cart/decrease")
    public String decrease(@RequestParam UUID bookId, Authentication authentication) {
        orderService.decreaseBookQuantity(authentication.getName(), bookId);
        return "redirect:/orders/cart";
    }

    @PostMapping("/cart/increase")
    public String increase(@RequestParam UUID bookId, Authentication authentication) {
        orderService.addBookToCart(authentication.getName(), bookId);
        return "redirect:/orders/cart";
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('order:write', 'order:update') or @orderService.isOrderOwner(#id, principal.id)")
    public String getOrderDetails(@PathVariable UUID id, Model model, Authentication authentication) {
        OrderDTO orderDTO = orderService.getById(id);
        model.addAttribute("order", orderDTO);

        boolean isClient = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_CLIENT"));
        boolean canManage = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("user:write") || a.equals("user:update"));

        model.addAttribute("isClient", isClient);
        model.addAttribute("canManage", canManage);
        model.addAttribute("statuses", OrderStatus.values());
        return "orders/details";
    }

    /**
     * Cancel by CLIENT — blocked when SHIPPED.
     */
    @PostMapping("/cancel/{id}")
    @PreAuthorize("@orderService.isOrderOwner(#id, principal.id)")
    public String cancelOrderAsClient(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrderAsClient(id);
            redirectAttributes.addFlashAttribute("message", "order.cancel.success");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    /**
     * Cancel by ADMIN or EMPLOYEE — blocked only for CANCELLED/COMPLETED.
     */
    @PostMapping("/cancelManage/{id}")
    @PreAuthorize("hasAnyAuthority('user:write', 'user:update')")
    public String cancelOrderAsManager(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrder(id);
            redirectAttributes.addFlashAttribute("message", "order.cancel.success");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    /**
     * Update status by ADMIN or EMPLOYEE — blocked for CANCELLED orders.
     */
    @PostMapping("/updateStatus/{id}")
    @PreAuthorize("hasAnyAuthority('user:write', 'user:update')")
    public String updateOrderStatus(@PathVariable UUID id,
                                    @RequestParam OrderStatus status,
                                    RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(id, status);
            redirectAttributes.addFlashAttribute("message", "order.status.updated");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    @PreAuthorize("hasAuthority('order:write')")
    @PostMapping("/cart/checkout")
    public String checkout(Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            orderService.checkoutCart(authentication.getName());
            redirectAttributes.addFlashAttribute("message", "Замовлення успішно оплачено!");
            return "redirect:/orders";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/orders/cart";
        }
    }

}
