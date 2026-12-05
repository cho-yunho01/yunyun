<script setup>
import api from '@/api/axios';
import { ref } from 'vue';

const deliveryStatus = ref('INACTIVE');

</script>

<template>
    <select v-model="deliveryStatus">
        <option value = "AVAILABLE">배달 중</option>
        <option value = "INACTIVE">비활성</option>
    </select>

</template>

<style scoped>
</style>