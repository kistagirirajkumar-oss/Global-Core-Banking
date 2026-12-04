import{LoaderCircle}from'lucide-react';
export function PageTitle({eyebrow,title,description,action}){return <div className="page-title"><div><div className="eyebrow">{eyebrow}</div><h1>{title}</h1>{description&&<p>{description}</p>}</div>{action}</div>}
export function Alert({error,success}){if(!error&&!success)return null;return <div className={`alert ${error?'alert-error':'alert-success'}`} role="status">{error||success}</div>}
export function Loading(){return <div className="center-state"><LoaderCircle className="spin"/> Loading…</div>}
export function Empty({title='Nothing here yet',children}){return <div className="empty"><div className="empty-icon">◌</div><b>{title}</b><span>{children}</span></div>}
export const money=n=>new Intl.NumberFormat('en-US',{style:'currency',currency:'USD'}).format(Number(n||0));
export const date=d=>d?new Date(d).toLocaleString():'';
