<script setup>
import api from '@/api/axios';
import { reactive,ref } from 'vue';
import { useRouter } from 'vue-router';
import Action from '@/components/common/Action.vue';

const router = useRouter();

const deliveryRider = reactive({
    userId : null,
    password : null,
    name : null,
    phoneNumber : null,
})

const ActionView = ref(false);

const message = "생성하시겠습니까?";
const resultTrue = "확인";
const resultFalse = "취소";

const request = async(data) => {
    const url = '/delivery/create'
    if(data){
        await api.post(url,deliveryRider);
        router.push("/")
        ActionView.value = false;
    }
    else{

    }
}
</script>

<template>
    <div class = "border">
        <div class = "box">

            <div class = "header">
                <h2>회원가입</h2>
            </div>

            <div class = "body">
                <div class = "data-box">
                    <div class = "input-label">
                        아이디
                    </div>
                    <input type = "text" v-model="deliveryRider.userId" class = "input-field" />
                </div>
                <div class = "data-box">
                    <div class = "input-label">
                        비밀번호
                    </div>
                    <input type = "text" v-model="deliveryRider.password" class = "input-field" />
                </div>
                <div class = "data-box">
                    <div class = "input-label">
                        이름
                    </div>
                    <input type = "text" v-model="deliveryRider.name" class = "input-field" />
                </div>
                <div class = "data-box">
                    <div class = "input-label">
                        휴대폰번호
                    </div>
                    <input type = "text" v-model="deliveryRider.phoneNumber" class = "input-field" />
                </div>

                <button @click="ActionView = true" class = "accept">생성</button>

                <div v-if="ActionView" class = "modal-overlay">
                    <div class = "modal-content">
                        <Action :message="message"
                        :resultTrue = "resultTrue"
                        :resultFalse="resultFalse"
                        @result="request"/>
                    </div>
                </div>
            </div>

        </div>
    </div>
</template>

<style scoped>
.border {
    border: 2px black solid;
    width: 500px;
    max-width: 90%;
    margin: 20px auto;

    display: flex;
    flex-direction: column;

    position: relative;
}
.box{
    /* border : 2px blue solid; */
    margin : 50px;
    display : flex;
    flex-direction: column;

}
.header {

}

.body{

}

.data-box{
    padding-bottom: 10px;
}

.input-label{

}
.input-field{
    width: 90%;
    height: 20px;
    box-sizing: box;

}

.modal-overlay {
    position: fixed;
    top: 0;
    left: 0;

    width: 100%;
    height: 100%;

    background-color: rgba(0, 0, 0, 0.5);

    display: flex;
    justify-content: center;
    align-items: center;

    z-index: 999;
}

.modal-content {
    background-color: white;
    padding: 20px;
    border-radius: 10px;

    min-width: 250px;
}

.accept {
    position: absolute;
    right: 10px;
    bottom: 10px;

    padding: 10px 25px;

    background-color: #2563eb;
    color: white;

    border: none;
    border-radius: 8px;

    font-size: 14px;
    font-weight: bold;

    cursor: pointer;

    transition: 0.2s;
}

.accept:hover {
    background-color: #1d4ed8;
}

.accept:active {
    transform: scale(0.95);
}
</style>