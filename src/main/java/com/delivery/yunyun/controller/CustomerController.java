package com.delivery.yunyun.controller;

import com.delivery.yunyun.domain.Customer;
import com.delivery.yunyun.dto.request.customer.CustomerLoginRequest;
import com.delivery.yunyun.dto.request.customer.CustomerRequest;
import com.delivery.yunyun.dto.request.customer.UpdateCustomerRequest;
import com.delivery.yunyun.dto.response.customer.CustomerInfoResponse;
import com.delivery.yunyun.dto.response.LoginResponse;
import com.delivery.yunyun.dto.response.store.StoreResponse;
import com.delivery.yunyun.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;

    // 1. 사용자 추가
    @PostMapping("/create")
    private ResponseEntity<Void> customerCreate(@RequestBody CustomerRequest request){
        customerService.customerCreate(request);
        return ResponseEntity.ok().build();
    }

    // 2. 사용자 수정
    @PutMapping("/update")
    private ResponseEntity<Void> customerUpdate(
            @AuthenticationPrincipal Customer customer,
            @RequestBody UpdateCustomerRequest request
    ){
        customerService.customerUpdate(customer.getCustomerId(), request);
        return ResponseEntity.ok().build();
    }

    // 3. 사용자 삭제
    @DeleteMapping("/delete")
    private ResponseEntity<Void> customerDelete(@AuthenticationPrincipal Long customerId){
        customerService.customerDelete(customerId);
        return ResponseEntity.ok().build();
    }

    // 4. 사용자 로그인
    @PostMapping("/login")
    private ResponseEntity<LoginResponse> login(@RequestBody CustomerLoginRequest request){
        LoginResponse loginResponse = customerService.login(request);
        return ResponseEntity.ok(loginResponse);
    }

    // 5. 사용자 정보
    @GetMapping("/info")
    private ResponseEntity<CustomerInfoResponse> customerInfo(@AuthenticationPrincipal Customer customer){
        CustomerInfoResponse customerInfoResponse = customerService.customerInfo(customer);
        return ResponseEntity.ok(customerInfoResponse);
    }

    // 6. 가맹점과 1대1대화 기능 추가

    // 7. 가게 찜하기
    @PostMapping("/favorite/{storeId}")
    public ResponseEntity<Void> addFavoriteStore(@AuthenticationPrincipal Customer customer, @PathVariable Long storeId){
        customerService.addFavoriteStore(customer, storeId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/favorite/{storeId}")
    public ResponseEntity<Void> deleteFavoriteStore(@AuthenticationPrincipal Customer customer, @PathVariable Long storeId){
        customerService.deleteFavoriteStore(customer, storeId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/favorite")
    public ResponseEntity<List<StoreResponse>> getFavoriteStores(@AuthenticationPrincipal Customer customer){
        List<StoreResponse> favoriteStores = customerService.getFavoriteStores(customer);
        return ResponseEntity.ok(favoriteStores);
    }


    // 테스트
    @GetMapping("/id")
    public ResponseEntity<Long> getId(@AuthenticationPrincipal Customer customer){
        System.out.println(customer.getName());
        return ResponseEntity.ok(customer.getCustomerId());
    }
}
