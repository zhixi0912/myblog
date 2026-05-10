<template>
  <div class="log-web-w">
    <!-- <div class="img-box">
      <Carousel :carousel-list="carouselList" :box-height="boxHeight"></Carousel>
    </div> -->
      <div class="login-box-bg" :class="acOn ? 'amOn':'amOut'"></div>
      <div class="login-box">
        <el-card class="box-card" >
          <template>
            <el-tabs v-model="activeName" @tab-click="handleClick" :stretch="true">
              <el-tab-pane label="登录" name="first"><Login /></el-tab-pane>
              <el-tab-pane label="注册" name="second"><Register /></el-tab-pane>
            </el-tabs>
          </template>
          <el-row>
            <el-col :span="12">
              <div class="grid-content">
                <el-tooltip class="item" effect="dark" content="QQ登录" placement="top">
                  <el-button icon="fa fa-qq" circle></el-button>
                </el-tooltip>
                <el-tooltip class="item" effect="dark" content="微信登录" placement="top">
                  <el-button icon="fa fa-weixin" circle></el-button>
                </el-tooltip>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </div>
      <div class="content"></div>
      <Footer />
  </div>
</template>

<script>
  import Carousel from '../../../components/public/HomeCarousel'  //引用幻灯片组件
  import Login from './login'  //引用帐号登录组件
  import Register from './register'  //注册
  export default {
    name: "login",
    data() {
      return {
        activeName: 'first',
        boxHeight:'500',
        carouselList:[
          {imgUrl:'./../../static/images/login/login-ban-01.jpg'},
          {imgUrl:'./../../static/images/login/login-ban-02.jpg'},
          {imgUrl:'./../../static/images/login/login-ban-03.jpg'},
        ],
        form: {
          name: '',
          region: '',
          date1: '',
          date2: '',
          delivery: false,
          type: [],
          resource: '',
          desc: ''
        },
        acOn:null,
      };
    },
    methods: {
      onSubmit() {
        console.log('submit!');
      }
    },
    methods: {
      handleClick(tab, event) {
        console.log('////////',tab, event);
        // if(tab.name === 'first'){
        //   this.acOn = false
        // } else {
        //   this.acOn = true
        // }
      },
      toReg(){
        this.$router.push({path: '/register'});
      }
    },
    created(){
      // this.activeName = first;
    },
    components:{
      Carousel,
      Login,
      Register
    }
  }
</script>

<style lang="scss" scoped>
.log-web-w{
  min-height: 100vh;
  width: 1200px;
  margin: 0 auto;
  margin-bottom: -40px;
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  .content {
    flex: 1;
  }
    .login-box-bg{
      width: 800px;
      height: 800px;
      position: absolute;
      left: 0;
      top: -200px;
      background: url("../../../../static/images/login/login-box-bg-2.png") no-repeat center;
      background-size: 100%;
    }
    .login-box{
        position: absolute;
        top: 50%;
        left: 50%;
        margin-top: -200px;
        width: 400px;
        .demo-ruleForm{
          // width: 300px;
        }
      }
    .login-box-bg.amOn{
      animation:lds-hourglass 2s 1;
      animation-fill-mode: both;
    }
    .login-box-bg.amOut{
      // animation:lds-hourglass-out 2s 1;
      // animation-fill-mode: both;
    }
}
  .carousel-box .el-carousel__container {
    height: 500px;
  }

  @keyframes lds-hourglass {
    0% {
      transform:rotate(0);
      animation-timing-function:cubic-bezier(.55,.055,.675,.19)
    }
    50% {
      transform:rotate(180deg);
      left: 200px;
      animation-timing-function:cubic-bezier(.215,.61,.355,1)
    }
    100% {
      left: 400px;
      transform:rotate(360deg)
    }
  }
  @keyframes lds-hourglass-out {
    0% {
      left: 400px;
      transform:rotate(0);
      animation-timing-function:cubic-bezier(.55,.055,.675,.19)
    }
    50% {
      transform:rotate(180deg);
      left: 200px;
      animation-timing-function:cubic-bezier(.215,.61,.355,1)
    }
    100% {
      left: 0px;
      transform:rotate(360deg)
    }
  }
  .el-carousel__item h3 {
    color: #475669;
    font-size: 18px;
    opacity: 0.75;
    line-height: 300px;
    margin: 0;
  }

  .el-carousel__item:nth-child(2n) {
    background-color: #99a9bf;
  }

  .el-carousel__item:nth-child(2n+1) {
    background-color: #d3dce6;
  }
</style>
