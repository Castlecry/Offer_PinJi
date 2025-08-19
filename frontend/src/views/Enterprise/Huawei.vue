<template>
  <div class="enterprise-page">
    <div class="enterprise-header-row">
      <img src="/huawei.png" alt="logo" class="logo" />
      <div class="enterprise-info">
        <h1>华为</h1>
        <div class="industry-location">科技 | 深圳</div>
        <p class="remark">构建万物互联的智能世界。</p>
      </div>
    </div>
    <div class="content">
      <pre class="pre">
华为成立于1987年，是全球领先的信息与通信技术（ICT）解决方案供应商。
我们致力于让数字世界惠及每个人、每个家庭、每个组织，构建万物互联的智能世界。
华为坚持以客户为中心，持续创新，推动社会进步与科技发展。
欢迎加入华为，与我们一起探索未来的无限可能！
      </pre>
    </div>
  </div>
</template>

<style scoped>
.enterprise-page {
  width: 100%;
  margin: 0 auto;
  padding-top: 32px;
}

.enterprise-header-row {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 48px;
}

.logo {
  width: 100px;
  height: 100px;
  border-radius: 20px;
  margin-right: 40px;
  margin-left: 40px;
  object-fit: cover;
  flex-shrink: 0;
}

.enterprise-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-width: 320px;
}

.enterprise-info h1 {
  font-size: 2.2rem;
  margin-bottom: 12px;
}

.industry-location {
  color: #888;
  margin-bottom: 10px;
  font-size: 1.1rem;
}

.remark {
  font-size: 1.1rem;
  color: #333;
}

.content {
  max-width: 600px;
  margin: 0 auto;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  padding: 32px 40px;
  text-align: left;
}

.content p {
  margin: 16px 0;
  line-height: 1.8;
}

.pre {
  font-family: inherit;      /* 让字体和页面一致 */
  font-size: 1rem;
  white-space: pre-wrap;     /* 保留换行，自动换行 */
  word-break: break-all;     /* 长单词换行 */
  line-height: 1.8;
  margin: 0;
  background: none;
  border: none;
  padding: 0;
}

@media (min-width: 700px) {
  .enterprise-page {
    display: flex;
    flex-direction: column;
    align-items: center;
  }
  .enterprise-header-row,
  .content {
    max-width: 600px;
    width: 100%;
  }
  .enterprise-header-row {
    justify-content: flex-start;
  }
}
</style>
