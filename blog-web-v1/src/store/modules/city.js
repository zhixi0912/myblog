

export default {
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
}
