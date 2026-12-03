import { Link } from 'react-router-dom'
import logoImage from '../assets/width_500.webp'

interface BrandProps {
 className?: string
 to?: string
}

export function Brand({ className = '', to = '/' }: BrandProps) {
 return (
 <Link
 className={`brand${className ? ` ${className}` : ''}`}
 to={to}
 aria-label="Tanager, ir para a agenda"
 >
 <span className="brand-mark">
 <img src={logoImage} alt="" />
 </span>
 <span>
 Tanager<span className="brand-period">.</span>
 </span>
 </Link>
 )
}
