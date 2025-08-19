<template>
  <div class="input-search medium" :class="size">
    <input
        ref="input"
        type="text"
        :placeholder="placeholder"
        :value="modelValue"
        @input="handleInput"
        @keyup.enter="handleSearch"
    />
    <span class="input-search-button" @click="handleSearch">
      <el-icon class="icons"><Search /></el-icon>
    </span>
  </div>
</template>

<script setup>
import { ref } from 'vue';

const props = defineProps({
  modelValue: String,       // v-model 绑定的值
  placeholder: String,      // 占位文本
  size: {                   // 尺寸控制
    type: String,
    default: 'medium',      // small/medium/large
    validator: (value) => ['small', 'medium', 'large'].includes(value)
  }
});

const emit = defineEmits(['update:modelValue', 'search']);

const input = ref(null);

// 处理输入事件
const handleInput = (e) => {
  emit('update:modelValue', e.target.value);
};

// 处理搜索事件（点击图标或按回车）
const handleSearch = () => {
  emit('search', props.modelValue);
};

// 暴露方法（可选）
defineExpose({
  focus: () => input.value.focus()
});
</script>

<style lang="less" scoped>
/* 保持你原有的样式不变 */
.input-search {
  margin-left: auto;
  margin-right: auto;
  height: 56px;
  width: 420px;
  min-width: 400px;
  max-width: @main-width;
  position: relative;
  border-radius: 30px;
  overflow: hidden;
  border: 1px solid @main-color;
  font-size: 16px;

  ::-webkit-input-placeholder {
    color: @secondary-text-color;
  }

  &.small {
    height: 40px;
    font-size: 14px;
    .input-search-button {
      height: 36px;
      width: 36px;
      top: 2px;
      .el-icon {
        top: 10px;
        left: 10px;
      }
    }
  }

  &.large {
    height: 60px;
    font-size: 20px;
  }

  input {
    font-size: inherit;
    height: 100%;
    width: 100%;
    line-height: 100%;
    color: #1f2329;
    border-color: transparent;
    padding: 19px 0 19px 25px;
    outline: none;
    background: white;
  }

  &-button {
    background: #3370ff;
    border: none;
    color: white;
    border-radius: 24px;
    font-size: 20px;
    line-height: 46px;
    height: 48px;
    width: 48px;
    min-width: auto;
    position: absolute;
    right: 5px;
    touch-action: manipulation;
    user-select: none;
    cursor: pointer;
    transition: padding 0.3s cubic-bezier(0.645, 0.045, 0.355, 1);
    display: inline-block;
    font-weight: normal;
    white-space: nowrap;
    text-align: center;
    top: 4px;

    &:hover {
      opacity: 0.9;
    }
  }
}

.el-icon {
  fill: white;
  position: absolute;
  top: 14px;
  left: 15px;
}
</style>