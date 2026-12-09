<script setup>
const props = defineProps({
    delivery : Object,
    header : String,
    buttons : {
        type : String,
        default : "DELIVERY"
    }
})

const emit = defineEmits([
    'accept',
    'cancel',
    'close'
])

const accept = (orderId) => {
    emit('accept', orderId)
}

const cancel = (orderId) => {
    emit('cancel', orderId)
}

const close = (orderId)=> {
    emit('close',orderId)
}
</script>

<template>
    <div class = "overlay">
        <div class = "modal">
            <h2>{{ props.header }}</h2>
            <div class = "container">
                <div>매장 명 : {{ props.delivery.storeName }}</div>
                <div>주문 ID : {{ props.delivery.orderId }}</div>
            </div>
            <div class = "button-wrapper"
                v-if ="props.buttons === 'DELIVERY'">
                <button @click = "accept(props.delivery.orderId)"
                    class ="button confirm">
                    수락
                </button>
                <button @click="cancel(props.delivery.orderId)"
                    class = "button cancel">
                    거절
                </button>
            </div>
            <div class = "button-wrapper"
                v-else>
                <button @click="close(props.delivery.orderId)" 
                    class = "button confirm">
                    확인
                </button>
            </div>
        </div>
    </div>
</template>

<style scoped>

.overlay{
    position: fixed;
    top: 0;
    left: 0;

    width: 100%;
    height: 100%;

    display: flex;
    justify-content: center;
    align-items: center;

    background: rgba(0, 0, 0, 0.5);

    z-index: 999;
}

.modal{
    background-color: white;
    padding: 20px;
    border-radius: 10px;
}

.button-wrapper{
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 10px;
}

.button{
    padding : 10px 20px;

    background-color: #2563eb;
    color: white;

    border:none;
    border-radius: 8px;

    cursor:pointer;
    transition: 0.2s;
}

/* 확인 버튼 */
.confirm {
    background-color: #2563eb;
}

.confirm:hover {
    background-color: #1d4ed8;
}

/* 취소 버튼 */
.cancel {
    background-color: #dc2626;
}

.cancel:hover {
    background-color: #b91c1c;
}

.button:active{
    transform: scale(0.95);
}
</style>