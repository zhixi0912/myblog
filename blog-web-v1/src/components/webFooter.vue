<template>
  <div class="footer">
    <div class="webFooter" id="webFooter">
      <div class="foot-nav">
        <div class="l-logo"></div>
        <div class="r-nav">
          <router-link v-for="(item,index) in navList" :key="index" :to="item.path">
            <el-button type="text">{{item.name}}</el-button>
          </router-link>
        </div>
      </div>
      <el-row>

      </el-row>
    </div>
  </div>
</template>

<script>
    export default {
        name: "webFooter",
        data(){
          return{
            navList: [
              {
                path: '/home',
                name: '首页',
              },
              {
                path: '/about',
                name: '关于',
              },
              {
                path: '/server',
                name: '服务',
              },
              {
                path: '/web',
                name: '网站',
              }
            ]
          }
        }
    }
</script>

<style scoped>
.footer{
  margin: 0 -20px;
}
.webFooter{
  width: 1200px;
  margin: 0 auto;
  text-align: center;
}
.foot-nav{

}
.l-logo{
  display: inline-block;
}
.r-nav{
  display: inline-block;
}
.el-button--text{
  margin-right: 10px;
  color: #666;
  text-decoration: none;
}
</style>
