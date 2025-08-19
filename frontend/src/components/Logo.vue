<template>
  <div class="logo">
    <img
      :src="isTransparent ? '/logo.png' : '/logo.png'"
      alt="logo"
      style="height: 50px; vertical-align: middle;"
    />
    <span class="site-name">PinJi</span>
  </div>
</template>

<script setup>
import {defineProps, toRefs} from 'vue'

const props = defineProps({
  isTransparent: {
    type: Boolean,
    default: false
  }
})

const {isTransparent} = toRefs(props)

</script>

<style lang="less" scoped>
.site-name {
  margin-left: 5px;
  font-size: 30px;
  vertical-align: middle;
  color: pink;
  font-family: SimHei;
}
</style>