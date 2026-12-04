<script setup>
import CustomerCreate from '@/components/CustomerCreate.vue';
import OwnerCreate from '@/components/OwnerCreate.vue';
import DeliveryRiderCreate from './deliveryRider/DeliveryRiderCreate.vue';
import { ref } from 'vue';

const userType = ref('customer');

</script>

<template>
    <div class = 'user-type'>
        <div>
            <button @click="userType = 'customer'">
                사용자
            </button>

            <button @click="userType = 'owner'">
                가맹점
            </button>

            <button @click="userType = 'deliveryRider'">
                배달원
            </button>
        </div>
    </div>

    <div v-if="userType === 'customer'">
        <CustomerCreate />
    </div>

    <div v-else-if = "userType === 'owner'">
        <OwnerCreate />
    </div>
    <div v-else>
        <DeliveryRiderCreate />
    </div>


</template>