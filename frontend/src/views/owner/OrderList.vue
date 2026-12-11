<script setup>
import api from '@/api/axios';
import OrderInfo from '@/components/OrderInfo.vue';
import { onMounted, onUnmounted, ref } from 'vue';
import OrderNotification from '@/components/OrderNotification.vue';
import {Client} from '@stomp/stompjs';
import SockJS from 'sockjs-client';

const orderList = ref([]);

const pendingOrderList = ref([]);

const newOrderResponse = ref([]);

const id = localStorage.getItem('id');

const matchedOrder = ref([]);


const orderRequest = async () => {
    const url = `/order/info/list`;
    const response = await api.get(url);
    orderList.value = response.data
    console.log(orderList.value);
    console.log('response의 값 : '+response.data)
}

const pendingOrderRequest = async () => {
    const url = `/order/info/pending/list`;
    const response = await api.get(url);
    pendingOrderList.value = response.data;
    
}
let stompClient = null;

onMounted(() => {
    getDeliveryInfo();
    orderRequest();
    pendingOrderRequest();

        stompClient = new Client({
            webSocketFactory: () => {
                return new SockJS('http://localhost:8080/ws/order')
            },
            onConnect: () => {
                console.log('WebSocket 연결 성공');

                stompClient.subscribe(`/topic/owner/order/${id}`, (message) => {
                    console.log("새 주문 도착!");
                    const orderId = JSON.parse(message.body)
                    orderRequest();
                    pendingOrderRequest();
                    getNotifications(orderId);
                })

                stompClient.subscribe(`/topic/owner/delivery/${id}`, (message) => {
                    console.log("매칭 완료!");
                    const delivery = JSON.parse(message.body)
                    matchedOrder.value.push(delivery);
                })
            }

        })

        stompClient.activate();
})

onUnmounted(() => {
    if(stompClient)
    stompClient.deactivate();
})
    const getDeliveryInfo = async () => {
        const url = `/mapping/owner/deliver/info`;
        const response = await api.get(url);

        const newList = response.data.filter(
            newItem => !matchedOrder.value.some(
                item => newItem.orderId === item.orderId
            )
        );

        matchedOrder.value.push(...newList);
    }

    const getNotifications = async (orderId) => {
        const url = `/order/get/${orderId}`;
        const response = await api.get(url);
        orderList.value.push(response.data);
        newOrderResponse.value.push(response.data);
    }

    const acceptOrder = async(orderId) => {
        const url = `/order/${orderId}/accept`
        await api.patch(url);
        orderList.value = orderList.value.filter(
            order => order.orderId !== orderId
        )

        newOrderResponse.value = newOrderResponse.value.filter(
            order => order.orderId !== orderId
        )
        orderRequest();
        pendingOrderRequest();
    }

    
    const cancelOrder = async(orderId) => {
        const url = `/order/${orderId}/cancel`
        await api.delete(url)
        orderList.value = orderList.value.filter(
            order => order.orderId !== orderId
        )


        newOrderResponse.value = newOrderResponse.value.filter(
            order => order.orderId !== orderId
        )
        orderRequest();
        pendingOrderRequest();
    }

    const close = (orderId) => {
        newOrderResponse.value = newOrderResponse.value.filter(
            order => order.orderId !== orderId
        )
    }

    const complete = async(orderId) => {
        const url = "/mapping/cooking"
        await api.post(url, {
            orderId : orderId
        })
    }

</script>

<template>
    <section class="order-section">
        <h1>확인 안 된 주문들</h1>

        <div v-for="orders in pendingOrderList" :key="orders.orderId" class="order-item">
            주문 ID : {{ orders.orderId }}

            <OrderInfo
                :order="orders"
                @accept="acceptOrder"
                @cancel="cancelOrder"
            />
        </div>
    </section>

    <section class="order-section confirmed">
        <h1>확인이 된 주문들</h1>

        <div class = "container">
            <div v-for="orders in orderList" :key="orders.orderId" class="order-item">
                주문 ID : {{ orders.orderId }}

                <OrderInfo
                    :order="orders"
                    button="ACCEPTED"
                    @accept="acceptOrder"
                    @cancel="cancelOrder"
                />

                <div class = "delivery">
                    <div class = "delivery-confirm"
                        v-if = "matchedOrder.some(delivery => delivery.orderId === orders.orderId)">
                        ✅ 매칭 완료!
                    </div>
                    <div v-else class = "delivery-pending">
                        ◷ 매칭 대기 중. . .
                    </div>

                    <button @click = "complete(orders.orderId)"
                        class = "complete">
                        😋 조리 완료
                    </button>
                </div>

            </div>

        </div>
    </section>

    <div v-if="newOrderResponse.length > 0">
        <OrderNotification
            v-for="order in newOrderResponse"
            :key="order.orderId"
            :order="order"
            @accept="acceptOrder"
            @cancel="cancelOrder"
            @close="close"
        />
    </div>
</template>

<style scoped>
.order-section {
    margin-bottom: 80px;
    display : flex;
    flex-direction: column;
}

.confirmed {
    margin-top: 80px;
}

.order-item {
    margin-bottom: 30px;
}

.delivery{
    display : flex;
    justify-content: center;
    align-items: center;
}


.delivery {
    display: flex;
    justify-content: center;
    align-items: center;
}

.delivery-confirm {
    padding: 10px 20px;
    background-color: #e5f7e9;
    color: #218838;
    border-radius: 8px;
    font-weight: bold;
}


.delivery-pending {
    padding: 10px 20px;
    background-color: #fff3cd;
    color: #856404;
    border-radius: 8px;
    font-weight: bold;
}

.complete{
    cursor: pointer;
    padding : 10px 20px;

    background-color: #2563eb;
    color: white;

    border:none;
    border-radius: 8px;

    transition : 0.2s;
}

.complete :hover{
    background-color: #1d4ed8;
}

.complete :active{
    transform: scale(0.95);
}
</style>