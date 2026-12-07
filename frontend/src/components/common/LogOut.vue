<script setup>
import { useRouter } from 'vue-router';
import { ref } from 'vue';
import Action from './Action.vue';

const router = useRouter();

const message = "정말로 로그아웃 하시겠습니까?"
const resultTrue = "확인"
const resultFalse = "취소"

const isLogOut = ref(false);

const logOut = (isTrue) => {
    if(isTrue){
        localStorage.removeItem('accessToken');
        router.push("/");
    }
    else{
        isLogOut.value = false;
    }
}

</script>

<template>
<button @click="isLogOut = true" class = "button">
    로그아웃
</button>

<div v-if="isLogOut">
    <Action :message="message"
    :resultTrue = "resultTrue"
    :resultFalse="resultFalse"
    @result="logOut" />
</div>
</template>

<style scoped>

.button {
    position: fixed;
    top: 16px;
    right: 20px;

    background-color: #60A5FA;
    color: white;

    padding: 10px 20px;
    border: none;
    border-radius: 8px;

    font-size: 14px;
    font-weight: 600;

    transition: 0.2s;
    cursor: pointer;
}

.button:hover {
    background-color: #3B82F6;
}

.button:active {
    transform: scale(0.96);
}

</style>