<script setup>
import api from '@/api/axios';
import LogOut from '@/components/common/LogOut.vue';
import { ref } from 'vue';

const deliveryStatus = ref('INACTIVE');

</script>

<template>
    <div class = "page">
        <div class = "container">
            <LogOut/>
            <div class = "status-wrapper">
                <select v-model="deliveryStatus" class = "status-select">
                    <option value = "AVAILABLE">배달 중</option>
                    <option value = "INACTIVE">비활성</option>
                </select>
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
</style>