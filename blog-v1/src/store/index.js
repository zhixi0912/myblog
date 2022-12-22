import Vue from 'vue';
import Vuex from 'vuex';

Vue.use(Vuex)

// import state from './state';
// import mutations from './mutations';
// import actions from './actions';
// import getters from './getters';
// import cityModules from './modules/city'

// const store = new Vuex.Store({
//   state,mutations,actions,getters,
//   modules:{
//     cityModules
//   }
// })

const store = new Vuex.Store({
  state: {
    user: 'admin',
    count:0
  },
  mutations: {
    getLogin(state) {

    },
    addCount(state, payload){
      state.count+=payload.num
    },
    reduceCount(state,payload){
      state.count-=payload.num
    }
  },
  actions: {//操作mutations中的方法，可以执行异步操作
    asyncReduceCount(context,payload){
      setTimeout(()=>{
        context.commit('reduceCount',payload)
      },200)
    }
  },
  getters: { //操作state中的数据进行缓存
    userName: state=>{
      return state.user+ '--vip'
    }
  },
  modules:{
    cityModules:{
      namespaced: true,//将模块名暴露出来
      state:{
        city: '上海'
      },
      mutations:{
        changeCity(state,payload) {
          state.city = payload.city
        }
      },
      actions: {
        toChangeCity(context,payload){
          context.commit('changeCity',payload)
        }
      },
      getters:{

      }
    },
    loginModules: {
      namespaced: true,//将模块名暴露出来
      state:{
        name: '一一'
      },
      mutations:{
        changeUser(state,payload) {
          state.name = payload.name
        }
      },
      actions: {
        toChangeCity(context,payload){
          context.commit('changeUser',payload)
        },
        getGlobalActions(contest){
          console.log('-------getGlobalActions----->',contest)
          contest.commit('changeUser',{name:'user'})//触发当前模块下的mutations
          contest.commit('addCount',{num:1},{root:true})//(root:true})触发全局mutations
        }
      },
      getters:{
        getGlobalCity(state,getters,rootState,rootGetters){
          console.log('------------>',state,getters,rootState,rootGetters)
        }
      }
    }
  }
})

export default store