<script setup>
import { onMounted,ref } from 'vue';
import api from '@/api/axios';
import OrderInfo from '@/components/OrderInfo.vue';

const orderList = ref([]);

const orderRequest = async () => {
    const url = "/order/customer/info"
    const response = await api.get(url);
    orderList.value = response.data;

    console.log("OrderList의 값");
    console.log(response.data)
}

onMounted(() => {
    orderRequest();
})

const cancel = () => {
    // 주문 취소
}
</script>

<template>
    <div class = "page">
        <div class ="container">
            <div class = "body">
                <div v-for="order in orderList" class = 'item'>
                    <OrderInfo :order="order" 
                        button="CUSTOMER" 
                        @cancel="cancel"
                        class = "item"
                        />
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
.page{
    display : flex;
    align-items: center;
    justify-content: center;
    
}

.container{
    width : 800px;
    height: 1000px;
    border : black 2px solid;
    
}

.body{
    display: flex;
    flex-direction : row;
    align-items: flex-start;
    flex-wrap: wrap;

}

.item{
    margin:10px;
}
</style>