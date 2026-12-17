<script setup>
import api from '@/api/axios';
import LogOut from '@/components/common/LogOut.vue';
import { ref,watch } from 'vue';
import { Client } from '@stomp/stompjs';
import { onMounted, onUnmounted } from 'vue';
import SockJS from 'sockjs-client';
import DeliveryNotification from '@/components/DeliveryNotification.vue';
import Action from '@/components/common/Action.vue';

const deliveryStatus = ref('AVAILABLE');
const id = localStorage.getItem("id");
let stompClient = null;

const action = ref(false);

const selectedOrderId = ref(null);

// 새로운 주문 배열
const newDeliveryResponse = ref([]);

// 픽업 요청 배열
const newPickUpResponse = ref([])

// 배달원이 배달해야할 배열
const delivery = ref([]);

onMounted(() => {
    getDelivery();

    stompClient = new Client({
        webSocketFactory: () => {
            return new SockJS("http://localhost:8080/ws/delivery")
        },
        onConnect: () => {
            console.log("WebSocket 연결 성공");

            stompClient.subscribe(`/topic/delivery/${id}`, (message) => {
                console.log("배달 요청 도착!");
                const request = JSON.parse(message.body);
                getNotifications(request);
                console.log(request.orderId);
            })

            stompClient.subscribe(`/topic/delivery/completed/${id}`, (message) => {
                console.log("픽업 요청 도착!")
                const request = JSON.parse(message.body);
                getNotifications(request);

            })
        }
    })

    stompClient.activate();
})

onUnmounted( () => {
    if(stompClient)
    stompClient.deactivate();
})


watch(deliveryStatus, async(status) => {
    const url = "/delivery/status"
    await api.post(url,{
        deliveryStatus: status
    } )
})

const getDelivery = async() => {
    const url = "/mapping/order/info"
    const response = await api.get(url);
    const newDeliveryList = response.data.filter(
        item => !delivery.value.some(
            deliveryItem => item.orderId === deliveryItem.orderId
        )
    )
    delivery.value.push(...newDeliveryList);
    
    }
    

const getNotifications = (request) => {
    if(request.type === 'DELIVERY'){
        newDeliveryResponse.value.push(request);
    }
    else{
        newPickUpResponse.value.push(request);
    }
}

// 배달 요청을 받을 경우
const acceptDelivery = async(orderId) => {
    const url = "/mapping/order/status"
    const response = await api.post(url,{
        orderId : orderId,
        status : 'MATCHING'
    })

    delivery.value.push(response.data)

    console.log(response.data);

    newDeliveryResponse.value = newDeliveryResponse.value.filter(
        order => order.orderId !== orderId
    )
}

// 배달 요청 취소할 경우
const cancelDelivery = async(orderId) => {
    newDeliveryResponse.value = newDeliveryResponse.value.filter(
        order => order.orderId !== orderId
    )
}

// 픽업 창닫기인대 수정 필요
const close = (orderId) => {
    newPickUpResponse.value = newPickUpResponse.value.filter(
        order => order.orderId !== orderId
    )
    const order = delivery.value.find(
        item => item.orderId === orderId
    )
    console.log(order);

    if(order){
        order.orderStatus = 'COOKING_COMPLETED';
    }

    
}

// 픽업 완료 메소드
const delivering = async(orderId) => {
    const url = `/mapping/order/status`
    const response = api.post(url,{
        orderId : orderId,
        status : 'DELIVERING'
    })

    const updateDelivery = delivery.value.find(
        delivery => delivery.orderId === orderId
    )

    console.log(updateDelivery);

    updateDelivery.orderStatus = 'DELIVERING';
}

// 배달 완료 메소드

const delivered = (orderId) => {
    action.value = true;
    selectedOrderId.value = orderId;
}

const result = async(value) => {
    const url = `/mapping/order/status`
    if(value){
        console.log('배달 완료!');
        api.post(url, {
        orderId : selectedOrderId.value,
        status : 'DELIVERED'
        })

        delivery.value = delivery.value.filter(
            item => item.orderId !== selectedOrderId.value
        )

        action.value = false;
        selectedOrderId.value = null;
    }
    else{
        console.log('배달완료 취소!')
        action.value = false;
        selectedOrderId.value = null;
    }
}

</script>

<template>
    <div v-if="newDeliveryResponse.length > 0">
        <DeliveryNotification 
        v-for="value in newDeliveryResponse"
        :key = "value.orderId"
        :delivery="value"
        header = "새 배달이 들어왔습니다!"
        buttons="DELIVERY"
        @accept="acceptDelivery"
        @cancel="cancelDelivery"/>
    </div>

    <div v-if = "newPickUpResponse.length > 0 ">
        <DeliveryNotification
        v-for="value in newPickUpResponse"
        :key = "value.orderId"
        :delivery="value"
        header="음식 조리가 완료되었습니다."
        buttons="PickUp"
        @close="close"/>
    </div>

    <div class = "page">
        <div class = "container">
            <LogOut/>
            <div class="delivery-status">
                    <h1
                        v-if="deliveryStatus === 'AVAILABLE'"
                        class="available"
                    >
                        🛵 배달 가능
                    </h1>

                    <h1
                        v-else
                        class="inactive"
                    >
                        🔴 비활성
                    </h1>
                </div>
            <div class = "status-wrapper">
                <select v-model="deliveryStatus" class = "status-select">
                    <option value = "AVAILABLE">배달 가능</option>
                    <option value = "INACTIVE">비활성</option>
                </select>
            </div>

            <div class="delivery-list">
                <div
                    class="delivery-card"
                    v-for="value in delivery"
                    :key="value.orderId"
                >
                    <div class="card-header">
                        <h2>{{ value.storeName }}</h2>

                        <span class="status-badge">
                            배달 진행 중
                        </span>
                    </div>

                    <div class="order-info">
                        <span>주문 번호</span>
                        <strong>#{{ value.orderId }}</strong>
                    </div>

                    <div class = "menu-info" v-for="menu in value.infoList"
                        :key ="menu.orderId">
                         메뉴 : {{ menu.menuName}}
                         수량 : {{ menu.quantity }}
                    </div>

                    <div class = "total-price">
                        가격 : {{ value.totalPrice }}
                    </div>

                    <div class="pickup-info">
                        <div v-if="value.orderStatus === 'COOKING_COMPLETED'">
                            <span class="pickup-complete">
                                음식 조리 완료
                            </span>
                        </div>

                        <div v-else-if="value.orderStatus === 'COOKING'">
                            <span class="pickup-waiting">
                                음식 조리 중
                            </span>
                        </div>

                        <div v-else>
                            <span class="delivering">
                                배달 중
                            </span>
                        </div>
                    </div>

                    <button
                        v-if="value.orderStatus === 'COOKING_COMPLETED'"
                        class="pickup-activate"
                        @click="delivering(value.orderId)"
                    >
                        픽업 완료!
                    </button>

                    <button
                        v-else-if ="value.orderStatus === 'COOKING'"
                        class="pickup-disabled"
                        disabled
                    >
                        픽업 대기 중
                    </button>

                    <button
                        v-else
                        class = "delivered"
                        @click="delivered(value.orderId)">
                        배달 완료
                    </button>
                </div>
            </div>
        </div>
    </div>
    <div v-if="action">
        <Action message="배달을 완료하겠습니까?" resultTrue ="확인" resultFalse="취소"
        @result="result" />
    </div>
</template>

<style scoped>
.page{
    display: flex;
    justify-content: center;

    height: 700px;
}

.container{
    border : 2px black solid;
    width: 100%;
    max-width: 1000px;

    height: 100%;
    
    margin-top: 60px;
}

.status-wrapper {
    position: relative;
    width: 150px;
}

.status-select {
    width: 100%;
    padding: 12px 35px 12px 15px;

    background-color: #EFF6FF;
    color: #2563EB;

    border: 1px solid #BFDBFE;
    border-radius: 8px;

    font-size: 14px;
    font-weight: 600;

    cursor: pointer;
    outline: none;

    appearance: none;
    transition: 0.2s;
}

/* 마우스를 올렸을 때 */
.status-select:hover {
    background-color: #DBEAFE;
    border-color: #60A5FA;
}

/* 선택 영역에 포커스가 있을 때 */
.status-select:focus {
    border-color: #3B82F6;
    box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.15);
}

/* 드롭다운 화살표 */
.status-wrapper::after {
    content: "▼";

    position: absolute;
    right: 13px;
    top: 50%;

    transform: translateY(-50%);

    color: #3B82F6;
    font-size: 10px;

    pointer-events: none;
}

.delivery-status h1 {
    font-size: 20px;
    font-weight: 700;
}

.delivery-status .available {
    color: #2563EB;
}

.delivery-status .inactive {
    color: #DC2626;
}


.delivery-list {
    display: flex;
    flex-wrap: wrap;
    gap: 20px;
    margin-top: 30px;
}

.delivery-card {
    width: 280px;
    padding: 22px;

    background-color: white;
    border: 1px solid #E5E7EB;
    border-radius: 14px;

    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);

    transition: 0.2s;
}

.delivery-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 10px;

    margin-bottom: 20px;
}

.card-header h2 {
    font-size: 19px;
    font-weight: 700;
    margin: 0;
}

.status-badge {
    padding: 5px 9px;

    background-color: #DBEAFE;
    color: #2563EB;

    border-radius: 20px;
    font-size: 11px;
    font-weight: 700;
}

.order-info {
    display: flex;
    justify-content: space-between;

    padding: 14px 0;
    border-top: 1px solid #E5E7EB;
    border-bottom: 1px solid #E5E7EB;
}

.order-info span {
    color: #6B7280;
    font-size: 13px;
}

.order-info strong {
    font-size: 14px;
}

.pickup-info {
    margin: 18px 0;
    text-align: center;
}

.pickup-complete {
    color: #16A34A;
    font-weight: 700;
}

.pickup-waiting {
    color: #D97706;
    font-weight: 700;
}

.delivering{
    color : gray;
    font-weight: 700;
}

.pickup-activate,
.pickup-disabled {
    width: 100%;
    padding: 12px;

    border: none;
    border-radius: 8px;

    font-size: 14px;
    font-weight: 700;
}

.pickup-activate {
    background-color: #2563EB;
    color: white;
    cursor: pointer;
}

.pickup-activate:hover {
    background-color: #1D4ED8;
}

.pickup-disabled {
    background-color: #E5E7EB;
    color: #9CA3AF;
    cursor: not-allowed;
}
.menu-info {
    display: flex;
    justify-content: space-between;
    align-items: center;

    padding: 12px 10px;
    margin-top: 8px;

    background-color: #F9FAFB;
    border-radius: 8px;

    font-size: 14px;
    color: #374151;
    font-weight: 500;
}
.total-price {
    display: flex;
    justify-content: flex-end;
    align-items: center;

    margin-top: 15px;
    padding-top: 15px;

    border-top: 1px solid #E5E7EB;

    font-size: 17px;
    font-weight: 700;
    color: #2563EB;
}

.delivered {
    width: 100%;
    padding: 12px;

    background-color: #DCFCE7;
    color: #15803D;

    border: 1px solid #BBF7D0;
    border-radius: 8px;

    font-size: 14px;
    font-weight: 700;
    transition: 0.2s;

    cursor: pointer;
}

.delivered:hover {
    background-color: #DCFCE7;
}

.delivered:active{
    transform: scale(0.96);
}
</style>