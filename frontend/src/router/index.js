import { createRouter, createWebHistory } from 'vue-router'
import CandidateList from '../views/CandidateList.vue'
import SystemInfoList from '../views/SystemInfoList.vue'
import InterviewRoom from '../views/InterviewRoom.vue'
import ResultList from '../views/ResultList.vue'
import ResultDetail from '../views/ResultDetail.vue'
import StartInterview from '../views/StartInterview.vue'

const routes = [
  {
    path: '/',
    name: 'StartInterview',
    component: StartInterview
  },
  {
    path: '/candidates',
    name: 'CandidateList',
    component: CandidateList
  },
  {
    path: '/systems',
    name: 'SystemInfoList',
    component: SystemInfoList
  },
  {
    path: '/interview/:id',
    name: 'InterviewRoom',
    component: InterviewRoom
  },
  {
    path: '/results',
    name: 'ResultList',
    component: ResultList
  },
  {
    path: '/result/:id',
    name: 'ResultDetail',
    component: ResultDetail
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
