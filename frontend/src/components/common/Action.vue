<script setup>
const props = defineProps({
    message: String,
    resultTrue: String,
    resultFalse: String
})

const emit = defineEmits([
    "result"
])

const reuslt = (value) =>{
    emit("result", value)
}

</script>

<template>
    <div class = "modal-overlay">
        <div class = "modal-content">
            <div class = "header">
                {{ message }}
            </div>
            <div class = "body">
                <button @click="reuslt(true)" class = "button confirm">
                    {{ props.resultTrue }}
                </button>
                <button @click="reuslt(false)" class = "button cancel">
                    {{ props.resultFalse }}
                </button>
            </div>
        </div>
    </div>
</template>

<style scoped>

.modal-overlay {
    position : fixed;
    top : 0;
    left : 0;

    width : 100%;
    height: 100%;

    background-color: rgba(0,0,0,0.5);

    display: flex;
    justify-content: center;
    align-items: center;

    z-index: 999;
}

.modal-content{
    background-color: white;
    padding:20px;
    border-radius: 10px;

    min-width: 250px;

    display: flex;
    flex-direction: column;
    height : 90px;
    max-height: 90%;
}

.header{
    flex: 1;
}

.body{
    display: flex;
    justify-content: flex-end;
    gap : 10px;
    margin-top: 20px;
    height: 40%;
}
.button{
    padding : 10px 20px;

    background-color: #2563eb;
    color: white;

    border:none;
    border-radius: 8px;

    /* font-size : 14px; */
    /* font-weight: bold; */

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