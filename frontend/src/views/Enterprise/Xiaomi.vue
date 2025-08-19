<template>
  <div class="enterprise-page">
    <div class="enterprise-header-row">
      <img src="/xiaomi.png" alt="logo" class="logo" />
      <div class="enterprise-info">
        <h1>小米</h1>
        <div class="industry-location">科技 | 北京</div>
        <p class="remark">与用户做朋友，做用户心中最酷的公司。</p>
      </div>
    </div>
    <div class="content">
      <pre class="pre">
小米公司成立于2010年，是一家专注于智能硬件和电子产品研发的创新型科技企业。
我们的愿景是让全球每个人都能享受科技带来的美好生活。
小米以“感动人心，价格厚道”为核心价值观，持续推动技术创新。
欢迎加入小米，与我们一起创造更多可能！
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
  margin-left: 40px; /* 给左侧留出间距 */
  object-fit: cover;
  flex-shrink: 0;
}

.enterprise-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
  /* 不用 align-items: center，默认左对齐 */
  min-width: 320px;
  /* 让文本宽度和下方内容对齐 */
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

/* 让 enterprise-header-row 和 xiaomi-content 左对齐 */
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
