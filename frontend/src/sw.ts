self.addEventListener('install', (event: any) => {
  self.skipWaiting()
})

self.addEventListener('activate', (event: any) => {
  ;(self as any).clients.claim()
})
