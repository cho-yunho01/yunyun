<script setup>

</script>

<template>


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