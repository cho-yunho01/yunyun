package com.delivery.yunyun.service;

import com.delivery.yunyun.domain.Menu;
import com.delivery.yunyun.domain.OrderItem;
import com.delivery.yunyun.domain.Owner;
import com.delivery.yunyun.domain.Store;
import com.delivery.yunyun.dto.request.menu.MenuRequest;
import com.delivery.yunyun.dto.response.deliveryRider.DeliveryOrderInfo;
import com.delivery.yunyun.error.CustomException;
import com.delivery.yunyun.error.ErrorCode;
import com.delivery.yunyun.repository.MenuRepository;
import com.delivery.yunyun.repository.OwnerRepository;
import com.delivery.yunyun.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuService {
    private final MenuRepository menuRepository;
    private final StoreRepository storeRepository;
    private final OwnerRepository ownerRepository;

    public void createMenu(Owner owner, MenuRequest request) {
        System.out.println(owner.getOwnerId()+"입니다.");
        Store store = storeRepository.findById(owner.getStoreId())
                .orElseThrow(() -> new CustomException(ErrorCode.STORE_NOT_FOUND)); // 상점이 존재하지 않음
        Menu menu = Menu.builder()
                .name(request.name())
                .price(request.price())
                .introduction(request.introduction())
                .store(store)
                .build();
        menuRepository.save(menu);
    }

    public void deleteMenu(Long menuId) {
        menuRepository.deleteById(menuId);
    }

    public void updateMenu(Long menuId, MenuRequest request) {
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow();

        if(request.name() != null){
            menu.setName(request.name());
        }

        if(request.price() != null){
            menu.setPrice(request.price());
        }

        if(request.introduction() != null){
            menu.setIntroduction(request.introduction());
        }

        menuRepository.save(menu);
    }

    public List<DeliveryOrderInfo> getOrderInfo(List<OrderItem> orderItems) {
        // 메뉴 ID 하나로 묶기
        List<Long> menuIds = orderItems.stream()
                .map(OrderItem::getMenuId)
                .toList();
        // 메뉴 LIST 뽑기
        List<Menu> menus = menuRepository.findAllById(menuIds);

        // 메뉴 ID, 메뉴로 MAP 만들기
        Map<Long, Menu> menuMap = menus.stream()
                .collect(Collectors.toMap(
                        Menu::getMenuId,
                        menu -> menu
                ));
        // 변환
        return orderItems.stream()
                .map(item -> {
                    return DeliveryOrderInfo.builder()
                            .menuName(menuMap.get(item.getMenuId()).getName())
                            .quantity(item.getQuantity())
                            .build();
                })
                .toList();
    }
}
