<script setup>
import api from '@/api/axios';
import { reactive } from 'vue';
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
    }
    else{

    }
}
</script>

<template>
    <div class = "body">
        <div class = "data-box">
            <div class = "input-label">
                아이디를 입력하시오.
            </div>
            <input type = "text" v-model="deliveryRider.userId" class = "input-field" />
        </div>
        <div class = "data-box">
            <div class = "input-label">
                비밀번호를 입력하시오.
            </div>
            <input type = "text" v-model="deliveryRider.password" class = "input-field" />
        </div>
        <div class = "data-box">
            <div class = "input-label">
                이름을 입력하시오.
            </div>
            <input type = "text" v-model="deliveryRider.name" class = "input-field" />
        </div>
        <div class = "data-box">
            <div class = "input-label">
                휴대폰번호를 입력하시오.
            </div>
            <input type = "text" v-model="deliveryRider.phoneNumber" class = "input-field" />
        </div>

        <button @click="ActionView = true">생성</button>

        <div v-if="ActionView">
            <Action :message="message"
            :resultTrue = "resultTrue"
            :resultFalse="resultFalse"
            @result="request"/>
        </div>
    </div>
</template>
