// SPDX-License-Identifier: GPL-3.0-only
// Photo-derived prototype. Measure/test fit before enclosing powered hardware.
// x=USB-to-cable direction; z=print bed up. All dimensions in millimetres.
part = "exploded"; // [base,lid,fit-tray,exploded,assembled,clearance-check]
pcb_length = 38;                 // Approximate from owner's ruler photos.
pcb_width = 19;                  // Seller figure, consistent with owner photos.
pcb_thickness = 1.6;             // Assumed laminate thickness; verify edge fit.
measured_total_height = 6.35;    // Owner: .25 inches, including components.
under_clearance = 3;             // Includes underside solder joints.
top_clearance = measured_total_height-pcb_thickness+1;
side_clearance = 0.6;
front_clearance = 1;
rear_clearance = 8;              // Mated white connector and wire bend room.
floor_thickness = 2;
lid_thickness = 2;
wall = 2;
side_band = 7;                   // Wide side walls hold screws outside PCB.
lip_clearance = 0.3;
vertical_play = 0.5;
usb_opening_width = 14;
usb_opening_bottom = 2.5;
usb_opening_top = 11.5;           // Generous aperture; validate USB insertion.
wire_opening_width = 8;
wire_opening_bottom = 2.5;
wire_opening_top = 11;
pilot_diameter = 1.7;            // M2 screw into printed plastic; tune for printer.
screw_clearance = 2.4;
rca_tab_length = 34;
rca_tab_width = 18;
rca_tab_thickness = 3;
tie_slot_length = 3.5;
tie_slot_width = 2.5;
$fn = 48;
eps = 0.02;

inner_width = pcb_width + 2*side_clearance;
body_length = pcb_length + front_clearance + rear_clearance + 2*wall;
body_width = inner_width + 2*side_band;
body_height = floor_thickness + under_clearance + pcb_thickness + top_clearance;
board_x = wall + front_clearance;
board_z = floor_thickness + under_clearance;
screw_x = [5, body_length-5];
screw_y = [-inner_width/2-side_band/2, inner_width/2+side_band/2];
assert(pcb_length>20 && pcb_width>10 && pcb_thickness>0);
assert(top_clearance>vertical_play+1 && under_clearance>=2);
assert(usb_opening_top>usb_opening_bottom && usb_opening_top<body_height);
assert(wire_opening_top>wire_opening_bottom && wire_opening_top<body_height);
assert(rca_tab_width>15 && rca_tab_length>=30);
assert(side_band>screw_clearance+2 && pilot_diameter<screw_clearance);

module outline(height) {
    translate([body_length/2,0,0]) linear_extrude(height)
        offset(r=2) square([body_length-4,body_width-4],center=true);
}

module cavity(z,h,clearance=0) {
    translate([wall+clearance,-inner_width/2+clearance,z])
        cube([body_length-2*wall-2*clearance,inner_width-2*clearance,h]);
}

module end_notches(top) {
    translate([-eps,-usb_opening_width/2,usb_opening_bottom])
        cube([wall+2*eps,usb_opening_width,top-usb_opening_bottom+eps]);
    translate([body_length-wall-eps,-wire_opening_width/2,wire_opening_bottom])
        cube([wall+2*eps,wire_opening_width,top-wire_opening_bottom+eps]);
}

// Ledges touch only the outer 0.5mm of the board at four corners. Verify that
// these do not hit solder/components on the actual revision; do not force fit.
module supports(z,h,inside_lid=false) {
    extent = inside_lid ? inner_width/2-lip_clearance : inner_width/2+eps;
    contact = pcb_width/2-0.5;
    for(x=[board_x+2,board_x+pcb_length-6], sign=[-1,1])
        translate([x,sign<0 ? -extent : contact,z])
            cube([4,extent-contact,h]);
}

module rca_tab() {
    difference() {
        union() {
            translate([body_length-1,-rca_tab_width/2,0])
                cube([rca_tab_length+1,rca_tab_width,rca_tab_thickness]);
            // Small side lips and roots keep the tab flat and support its joint.
            for(s=[-1,1]) {
                translate([body_length-1,s<0 ? -rca_tab_width/2 : rca_tab_width/2-1.2,0])
                    cube([rca_tab_length+1,1.2,rca_tab_thickness+1]);
                hull() {
                    translate([body_length-1,s<0 ? -rca_tab_width/2 : rca_tab_width/2-1.6,0])
                        cube([1,1.6,8]);
                    translate([body_length+7,s<0 ? -rca_tab_width/2 : rca_tab_width/2-1.6,0])
                        cube([1,1.6,rca_tab_thickness]);
                }
            }
        }
        for(x=[body_length+11,body_length+24], y=[-6,6])
            translate([x-tie_slot_length/2,y-tie_slot_width/2,-eps])
                cube([tie_slot_length,tie_slot_width,rca_tab_thickness+2*eps]);
    }
}

module base() {
    difference() {
        union() {
            difference() {
                outline(body_height);
                cavity(floor_thickness,body_height+eps);
                end_notches(body_height);
            }
            supports(floor_thickness,under_clearance);
            rca_tab();
        }
        for(x=screw_x,y=screw_y)
            translate([x,y,floor_thickness])
                cylinder(h=body_height,d=pilot_diameter);
        // Optional small zip tie restrains the pigtail inside the case.
        for(y=[-4,4])
            translate([board_x+pcb_length+3,y-1.25,-eps])
                cube([3.5,2.5,floor_thickness+2*eps]);
    }
}

// Prints outer face down, retaining features up; flip about x for assembly.
module lid() {
    difference() {
        union() {
            outline(lid_thickness);
            difference() {
                cavity(lid_thickness-eps,1.2+eps,lip_clearance);
                cavity(lid_thickness-2*eps,1.2+3*eps,lip_clearance+1);
                translate([-eps,-usb_opening_width/2-1,0])
                    cube([wall+3,usb_opening_width+2,20]);
                translate([body_length-wall-3,-wire_opening_width/2-1,0])
                    cube([wall+4,wire_opening_width+2,20]);
            }
            // Hold-downs are over the same bare-edge ledges, not over chips.
            supports(lid_thickness-eps,top_clearance-vertical_play+eps,true);
            translate([lip_clearance,-usb_opening_width/2+lip_clearance,lid_thickness-eps])
                cube([wall-2*lip_clearance,usb_opening_width-2*lip_clearance,
                      body_height-usb_opening_top+eps]);
            translate([body_length-wall+lip_clearance,-wire_opening_width/2+lip_clearance,lid_thickness-eps])
                cube([wall-2*lip_clearance,wire_opening_width-2*lip_clearance,
                      body_height-wire_opening_top+eps]);
        }
        for(x=screw_x,y=screw_y)
            translate([x,y,-eps]) cylinder(h=lid_thickness+1,d=screw_clearance);
        for(x=[board_x+9,board_x+16,board_x+23])
            translate([x,-5,-eps]) cube([2,10,lid_thickness+2*eps]);
    }
}

module fit_tray() {
    // Cheap open tray checks footprint/edge supports without a height assumption.
    fit_floor = 1.2;
    fit_height = fit_floor+under_clearance+0.8;
    difference() {
        union() {
            difference() {
                outline(fit_height);
                cavity(fit_floor,fit_height+eps);
                end_notches(fit_height);
            }
            supports(fit_floor,under_clearance);
        }
        for(x=screw_x,y=screw_y)
            translate([x,y,-eps]) cylinder(h=fit_height+1,d=screw_clearance);
    }
}

module board_envelope() {
    color([0.12,0.4,0.8,0.6]) translate([board_x,-pcb_width/2,board_z])
        cube([pcb_length,pcb_width,pcb_thickness]);
    color([0.65,0.65,0.68,0.7]) translate([board_x-15,-6,board_z-1])
        cube([18,12,5.5]); // Illustrative only, not measured connector geometry.
}

if(part=="base") base();
else if(part=="lid") lid();
else if(part=="fit-tray") fit_tray();
else if(part=="clearance-check") {
    intersection() {
        base();
        translate([0,0,body_height+lid_thickness]) rotate([180,0,0]) lid();
    }
}
else if(part=="assembled" || part=="exploded") {
    color([0.25,0.3,0.36]) base();
    board_envelope();
    color([0.12,0.58,0.57]) translate([0,0,body_height+lid_thickness+(part=="exploded" ? 14 : 0)])
        rotate([180,0,0]) lid();
} else assert(false,"Unknown part");

echo(case_body_mm=[body_length,body_width,body_height+lid_thickness],
     overall_with_rca_tab_mm=[body_length+rca_tab_length,body_width,body_height+lid_thickness]);
