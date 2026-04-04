import Vue from 'vue'
import VueRouter from 'vue-router'
import HomeView from '../views/HomeView.vue'
import UsersView from '../views/UsersView.vue'
import AboutView from '../views/AboutView.vue'
import LoginView from '../views/LoginView.vue'
import LayoutView from '../views/LayoutView.vue'
import RegisterView from '../views/RegisterView.vue'
import GoodView from '../views/GoodView.vue'
import TypeView from '../views/TypeView.vue'
import StationView from '../views/StationView.vue'
import EmployView from '@/views/EmployView'
import TicketView from '../views/TicketView.vue'
import AddressView from '@/views/AddressView'
import OrderView from '../views/OrderView.vue'
import LogView from '../views/LogView.vue'
import HelpView from '@/views/HelpView' 
// 1. 引入新组件
import SchoolView from '../views/SchoolView.vue' 
// import BossSchoolView from '../views/BossSchoolView.vue' 
import BossEmployView from '../views/BossEmployView.vue' 
import BossGoodView from '../views/BossGoodView.vue'
import BossUsersView from '../views/BossUsersView.vue'
import BossTypeView from '../views/BossTypeView.vue'
import BossHomeView from '../views/BossHomeView.vue'
import BossLayoutView from '../views/BossLayoutView.vue'
import BossOrderView from '../views/BossOrderView.vue'



Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: LoginView
  },
  {
    path: '/register',
    name: 'Register',
    component: RegisterView
  },
  {
    path: '/',
    name: 'Layout',
    component: LayoutView,
    children: [
      {
        path: '',
        name: 'home',
        component: HomeView
      },
      {
        path: 'users',
        name: 'users',
        component: UsersView
      },
      // 2. 添加学校管理子路由
      {
        path: 'school',
        name: 'school',
        component: SchoolView
      },
      {
        path: 'about',
        name: 'about',
        component: AboutView
      },
      {
        path: 'good',
        name: 'good',
        component: GoodView
      },
      {
        path: 'address',
        name: 'address',
        component: AddressView
      },
      {
        path: 'type',
        name: 'type',
        component: TypeView
      },
      {
        path: 'station',
        name: 'station',
        component: StationView
      },
      { 
        path: 'employee',
        name: 'employee',
        component: EmployView
      },
      {
        path: 'ticket',
        name: 'ticket',
        component: TicketView
      },
      {
        path: 'order',
        name: 'order',
        component: OrderView
      },
      {
        path: 'log',
        name: 'log',
        component: LogView
      },
      {
        path: 'help',
        name: 'help',
        component: HelpView
      },

    ]
  },
  {
    path: '/',
    name: 'bossLayout',
    component: BossLayoutView,
    children: [
      {
        path: 'bossEmploy',
        name: 'bossEmploy',
        component: BossEmployView
      },
      {
        path: 'bossGood',
        name: 'bossGood',
        component: BossGoodView
      },
      // {
      //   path: 'bossSchool',
      //   name: 'bossSchool',
      //   component: BossSchoolView
      // },
      {
        path: 'bossType',
        name: 'bossType',
        component:BossTypeView
      },
      {
        path: 'bossUsers',
        name: 'bossUsers',
        component:BossUsersView
      },
      {
        path: 'bossHome',
        name: 'bossHome',
        component:BossHomeView
      },
      {
        path: 'bossOrder',
        name: 'bossOrder',
        component:BossOrderView
      },
    ]
  },
  
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to,from,next) =>{
  if(to.path === '/login' ){
    next();
  }
  const user = localStorage.getItem('user');
  if(!user && to.path !== '/login' && to.path !== '/register'){
    return next('/login');
  }
  next();
});

export default router