import { createWebHistory, createRouter } from "vue-router";
import type { RouteRecordRaw } from "vue-router";

const routes: Array<RouteRecordRaw> = [
  {
    path: "/",
    name: "home",
    component: () => import("./components/Home.vue"),
    props: true
  },
  {
    path: "/image/:id",
    name: "imageDetail",
    component: () => import("./components/ImageDetail.vue"),
    props: ({ params }) => ({ id: Number(params.id) || 0 })
  },
  {
    path: "/utilisateurs/:username/:password",
    name: "utilisateurDetail",
    component: () => import("./components/UtilisateurDetail.vue"),
    props: ({ params }) => ({ username: String(params.username) || '' ,  password: String(params.password) || ''})
  },
  {
    path: "/import",
    name: "import",
    component: () => import("./components/Import.vue"),
    props: true
  },
  {
    path: "/save",
    name: "save",
    component: () => import("./components/Save.vue"),
    props: true
  },
  {
    path: "/delete",
    name: "delete",
    component: () => import("./components/Delete.vue"),
    props: true
  },
  {
    path: "/sign_in",
    name: "sign_in",
    component: () => import("./components/Sign_in.vue"),
    props: true
  },
  {
    path: "/sign_out",
    name: "sign_out",
    component: () => import("./components/Sign_out.vue"),
    props: true
  },
  {
    path: "/sign_up",
    name: "sign_up",
    component: () => import("./components/Sign_up.vue"),
    props: true
  },
  {
    path: "/:pathMatch(.*)*",
    name: "404",
    component: () => import("./components/Help.vue"),
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;