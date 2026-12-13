import Button from './ui/Button';
import './Sidebar.css';
import { useState } from 'react';
import ColorDotButton from './ui/ColorDotButton';

const COLORS = ["#ffb3ba", "#ffdfba", "#ffffba", "#baffc9", "#bae1ff"];

export default function Sidebar({ onColorSelect }){
    const [isAddMenuOpen, setIsAddMenuOpen] = useState(false);
    const [showColorDots, setShowColorDots] = useState(false);

    const toggleAddMenu = () => {
      if(isAddMenuOpen){
        setIsAddMenuOpen(false);
        setTimeout(() => {
          setShowColorDots(false);
        }, 450);
      } else{
        setShowColorDots(true);
        setIsAddMenuOpen(true);
      }
    };

    const handleColorPick = (color) => {
      onColorSelect(color);
      if(isAddMenuOpen){
        toggleAddMenu();
      }
    };

    return (
        <div className="side-bar">
        <div className="logo">Notess</div>
        <Button
          content={"+"}
          size={"5vh"}
          onClick={toggleAddMenu}
        />
        {showColorDots &&
          <div className={`color-dots ${isAddMenuOpen ? "dots-opening" : "dots-closing"}`}>
            {COLORS.map((color) => (
              <ColorDotButton key={color} color={color} onClick={() => handleColorPick(color)}/>
            ))}
          </div>
        }
      </div>
    );
}
