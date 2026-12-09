<script setup>
import api from '@/api/axios';
import LogOut from '@/components/common/LogOut.vue';
import { ref,watch } from 'vue';
import { Client } from '@stomp/stompjs';
import { onMounted, onUnmounted } from 'vue';
import SockJS from 'sockjs-client';
import DeliveryNotification from '@/components/DeliveryNotification.vue';

const deliveryStatus = ref('INACTIVE');
const id = localStorage.getItem("id");
let stompClient = null;

// 새로운 주문 배열
const newDeliveryResponse = ref([]);

// 픽업 요청 배열
const newPickUpResponse = ref([])

// 배달원이 배달해야할 배열
const delivery = ref([]);

onMounted(() => {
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

const getNotifications = (request) => {
    if(request.type === 'DELIVERY'){
        newDeliveryResponse.value.push(request);
    }
    else{
        newPickUpResponse.value.push(request);
    }
}

const acceptDelivery = async(orderId) => {
    const url = "/delivery/order/status"
    await api.post(url,{
        orderId : orderId,
        status : 'MATCHING'
    })

    const deliveryOrder = newDeliveryResponse.value.find(
        order => order.orderId === orderId
    )

    delivery.value.push({
        ...deliveryOrder,
        pickUp : false
    })

    newDeliveryResponse.value = newDeliveryResponse.value.filter(
        order => order.orderId !== orderId
    )
}

const cancelDelivery = async(orderId) => {
    newDeliveryResponse.value = newDeliveryResponse.value.filter(
        order => order.orderId !== orderId
    )
}

const close = (orderId) => {
    newPickUpResponse.value.filter(
        order => order.orderId !== orderId
    )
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
        :buttons="PickUp"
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

            <div class = "order-status">
                {{ delivery.storeName }}
                주문 ID : {{ delivery.orderId }}
                <div v-if="delivery.pickUp">
                    <button class = "pickup-activate">
                        픽업 완료!
                    </button>
                </div> 
                <div v-else>
                    조리 중 . . . 
                </div>

            </div>
        </div>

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
    border : 2px black solid;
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
</style>