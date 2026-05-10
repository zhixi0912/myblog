


export default {
    getLogin(state) {

    },
    addCount(state, payload){
      state.count+=payload.num
    },
    reduceCount(state,payload){
      state.count-=payload.num
    }
}
