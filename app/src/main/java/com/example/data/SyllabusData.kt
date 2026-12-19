package com.example.data

import com.example.data.model.AdvTier
import com.example.data.model.Chapter
import com.example.data.model.Subject

object SyllabusData {

    private val mainFocusMap: Map<String, List<String>> = mapOf(
        // Physics (verbatim from HTML prototype)
        "Kinematics" to listOf("Projectile motion", "Relative velocity (river-boat, rain)", "Motion graphs", "Free fall"),
        "Laws of Motion & Friction" to listOf("Pulley and block systems", "Friction on an incline", "Circular motion and banking", "Pseudo force"),
        "Work, Energy & Power" to listOf("Work-energy theorem", "Collisions and coefficient of restitution", "Spring energy", "Power"),
        "Rotational Motion" to listOf("Moment of inertia and axis theorems", "Rolling motion", "Angular momentum conservation", "Centre of mass"),
        "Gravitation" to listOf("Orbital and escape velocity", "Variation of g", "Kepler's laws", "Satellite energy"),
        "Thermodynamics & KTG" to listOf("First law and PV processes", "Carnot engine", "Degrees of freedom and Cp/Cv", "Calorimetry"),
        "Oscillations & Waves" to listOf("SHM energy and time period", "Spring and pendulum", "Standing waves in strings and pipes", "Doppler effect and beats"),
        "Electrostatics" to listOf("Gauss law", "Capacitor combinations and dielectrics", "Potential of charge distributions", "Dipole"),
        "Current Electricity" to listOf("Kirchhoff's laws", "Meter bridge and potentiometer", "Heating effect", "RC circuits"),
        "Magnetism & EMI" to listOf("Motion of charge in magnetic field", "Biot–Savart law", "Motional EMF and Lenz law", "LCR and AC circuits"),
        "Optics" to listOf("Lens and mirror formula", "Refraction and TIR", "Prism", "YDSE"),
        "Modern Physics" to listOf("Photoelectric effect", "Bohr model", "Radioactive decay", "Binding energy"),
        // Chemistry
        "Mole Concept" to listOf("Limiting reagent problems", "Molarity & molality conversions", "Equivalent concept & n-factor", "Empirical formula"),
        "Atomic Structure" to listOf("Quantum numbers & orbital nodes", "Bohr radius, velocity & energy", "Photoelectric & de Broglie", "Electronic configuration exceptions"),
        "Periodic Table" to listOf("Ionization energy exceptions", "Atomic & ionic radii trends", "Electron gain enthalpy", "Nature of oxides"),
        "Chemical Bonding" to listOf("VSEPR shapes & lone pairs", "Hybridization & bond angle", "MOT bond order & magnetism", "Hydrogen bonding & dipole moment"),
        "Chemical Thermodynamics" to listOf("Hess law & enthalpy of formation", "Entropy & ΔG spontaneity", "Work in isothermal/adiabatic steps", "Bond enthalpy estimates"),
        "Chemical Equilibrium" to listOf("Kp–Kc relation & Le Chatelier", "Buffer pH & Henderson equation", "Solubility product & common ion", "Salt hydrolysis"),
        "Electrochemistry" to listOf("Nernst equation & cell EMF", "Faraday electrolysis calculations", "Molar conductance & Kohlrausch", "Gibbs energy & K relationship"),
        "Chemical Kinetics" to listOf("First-order half-life & rate law", "Arrhenius activation energy", "Order vs molecularity", "Zero-order graphs"),
        "General Organic Chemistry" to listOf("Carbocation & carbanion stability", "Acidic & basic strength orders", "Resonance & hyperconjugation", "Optical & geometrical isomerism"),
        "Organic Reactions" to listOf("SN1 vs SN2 & E1 vs E2", "Aldol, Cannizzaro & Haloform", "Named conversions (Sandmeyer, Reimer-Tiemann)", "Amines basicity & diazonium salts"),
        "Coordination Compounds" to listOf("CFT splitting & CFSE", "Magnetic moment (spin-only)", "IUPAC naming & isomerism", "Valence bond hybridization"),
        "Inorganic: p, d & f Block" to listOf("Oxoacids & oxidation states", "KMnO4 & K2Cr2O7 reactions", "Lanthanoid contraction effects", "Inert pair effect trends"),
        // Maths
        "Trigonometry" to listOf("Compound angle identities", "Inverse trig principal values", "General trig equations", "Sine & cosine rule"),
        "Quadratic Equations & Complex Numbers" to listOf("Nature & location of roots", "Sum/product of roots", "Argand plane locus & rotation", "Cube roots of unity"),
        "Sequences & Series" to listOf("AP/GP nth term & sums", "AM–GM–HM min/max problems", "Telescoping special series", "Infinite GP sums"),
        "Permutations, Combinations & Binomial" to listOf("Arrangements with constraints", "Distribution of identical objects", "Binomial general & middle term", "Remainder problems via binomial"),
        "Matrices & Determinants" to listOf("Adjoint & inverse properties", "System of linear equations (Cramer)", "Determinant row/column operations", "Symmetric & skew-symmetric"),
        "Straight Lines & Circles" to listOf("Point-to-line distance & foot", "Family of lines & circles", "Tangent, normal & chord of contact", "Radical axis & orthogonality"),
        "Conic Sections" to listOf("Standard parabola tangent/normal", "Ellipse eccentricity & focal chord", "Hyperbola asymptotes & director circle", "Parametric locus problems"),
        "Limits, Continuity & Derivatives" to listOf("Standard exponential/trig limits", "L'Hospital & series expansion", "Checking differentiability at corners", "Implicit & parametric derivatives"),
        "Application of Derivatives" to listOf("Local maxima/minima & endpoints", "Monotonicity intervals", "Tangent/normal slope problems", "Rolle's theorem & LMVT"),
        "Integration" to listOf("King's property ∫f(a+b−x)dx", "Substitution & integration by parts", "Area bounded between curves", "Walli's & periodic integral rules"),
        "Differential Equations" to listOf("Linear first-order IF method", "Variable separable forms", "Homogeneous substitution y=vx", "Exact differential recognition"),
        "Vectors & 3D" to listOf("Shortest distance between skew lines", "Scalar triple product & coplanarity", "Distance & image from plane", "Angle between line and plane"),
        "Probability" to listOf("Bayes theorem tree diagrams", "Conditional probability", "Binomial distribution mean/variance", "Total probability theorem"),
        "Basic Algebra" to listOf("Logarithm & exponent laws", "Algebraic identities & factoring", "Linear inequalities & modulus", "Basic coordinate geometry")
    )

    private fun ch(
        s: String,
        title: String,
        cls: Int,
        weight: Int,
        tier: String,
        prereqs: List<String>,
        topics: String,
        formulas: String,
        note: String
    ): Chapter = Chapter(
        title = title,
        subject = Subject.fromCode(s),
        classLevel = cls,
        weightage = weight,
        advTier = AdvTier.fromCode(tier),
        prerequisites = prereqs,
        topics = topics.split(";").map { it.trim() }.filter { it.isNotEmpty() },
        formulas = formulas.split(";").map { it.trim() }.filter { it.isNotEmpty() },
        quickNote = note,
        mainFocus = mainFocusMap[title].orEmpty()
    )

    val allChapters: List<Chapter> = listOf(
        // Physics (12)
        ch("P", "Kinematics", 11, 4, "M", listOf("Trigonometry", "Limits, Continuity & Derivatives"),
            "Relative motion; projectile motion; v–t and x–t graphs; river-boat",
            "v=u+at; s=ut+½at²; v²=u²+2as; Range=u²sin2θ/g; Hmax=u²sin²θ/2g",
            "Slope of x–t is velocity, slope of v–t is acceleration, area under v–t is displacement. Split 2D motion into independent x and y parts."),
        ch("P", "Laws of Motion & Friction", 11, 5, "H", listOf("Kinematics", "Vectors & 3D"),
            "Free-body diagrams; pulleys; constraint relations; friction on inclines; circular motion",
            "F=ma; f(s)max=μsN; a=g(sinθ−μcosθ); ac=v²/r; banking tanθ=v²/rg",
            "Draw the free-body diagram first. Write F=ma along each axis. Check the direction of friction before solving."),
        ch("P", "Work, Energy & Power", 11, 4, "M", listOf("Laws of Motion & Friction", "Integration"),
            "Work-energy theorem; conservative forces; collisions; potential energy curves",
            "W=F·s=∫F dx; KE=½mv²; U=mgh; e=(v2−v1)/(u1−u2); P=F·v",
            "Use energy when the path is complicated and only end states matter. Use momentum for collisions."),
        ch("P", "Rotational Motion", 11, 6, "H", listOf("Work, Energy & Power", "Vectors & 3D"),
            "Moment of inertia; torque; rolling without slipping; angular momentum",
            "I=Σmr²; τ=Iα; L=Iω; KE(roll)=½mv²(1+k²/R²); Ring MI=MR², Disc=½MR², Sphere=⅖MR²",
            "Rolling without slipping means v=ωR. Use parallel and perpendicular axis theorems to shift the axis."),
        ch("P", "Gravitation", 11, 3, "L", listOf("Work, Energy & Power", "Rotational Motion"),
            "Orbital speed; escape velocity; Kepler's laws; satellites",
            "F=Gm1m2/r²; g=GM/R²; ve=√(2gR); vo=√(GM/r); T²∝r³",
            "Total energy of a satellite is −GMm/2r. Escape speed is √2 times orbital speed."),
        ch("P", "Thermodynamics & KTG", 11, 7, "H", listOf("Mole Concept", "Integration"),
            "First law; PV processes; heat engines; Carnot; degrees of freedom; calorimetry",
            "ΔU=Q−W; W=∫PdV; PVγ=const; Cp−Cv=R; η=1−T2/T1; U=(f/2)nRT",
            "Check the sign of W on every PV diagram. Area enclosed in a cycle equals net work."),
        ch("P", "Oscillations & Waves", 11, 6, "H", listOf("Rotational Motion", "Trigonometry"),
            "SHM; spring-mass; pendulum; standing waves; Doppler effect; beats",
            "x=Asin(ωt+φ); T=2π√(m/k); T=2π√(l/g); v=fλ; f'=f(v±vo)/(v∓vs); fbeat=|f1−f2|",
            "In SHM, a=−ω²x. Maximum speed is Aω at the mean position."),
        ch("P", "Electrostatics", 12, 7, "H", listOf("Gravitation", "Integration"),
            "Gauss law; potential; capacitors; dielectrics; field of charge distributions",
            "F=kq1q2/r²; E=kq/r²; V=kq/r; C=ε0A/d; U=½CV²; Φ=Q/ε0",
            "Pick a Gaussian surface that matches the symmetry. Capacitors in series share charge, in parallel share voltage."),
        ch("P", "Current Electricity", 12, 7, "H", listOf("Electrostatics"),
            "Kirchhoff laws; meter bridge; potentiometer; Wheatstone bridge; RC circuits",
            "V=IR; R=ρl/A; P=VI; Σi=0, ΣV=0; ε=V+Ir; τ=RC",
            "Apply Kirchhoff's loop and node rules, then simplify symmetry. In steady state a capacitor carries no current."),
        ch("P", "Magnetism & EMI", 12, 9, "H", listOf("Current Electricity", "Rotational Motion", "Vectors & 3D"),
            "Biot–Savart; Ampere law; force on charges and wires; Faraday law; LR circuits; AC",
            "F=qv×B; B=μ0I/2πr; ε=−dΦ/dt; ε=Blv; L=μ0N²A/l; Xl=ωL, Xc=1/ωC",
            "Lenz's law gives the direction of induced current. It always opposes the change in flux."),
        ch("P", "Optics", 12, 8, "M", listOf("Trigonometry"),
            "Mirrors and lenses; refraction; prism; YDSE; diffraction; polarization",
            "1/v−1/u=1/f; n1sinθ1=n2sinθ2; β=λD/d; Lens maker 1/f=(n−1)(1/R1−1/R2)",
            "Use sign conventions consistently. In YDSE, bright fringes need path difference nλ."),
        ch("P", "Modern Physics", 12, 9, "H", listOf("Electrostatics", "Atomic Structure"),
            "Photoelectric effect; Bohr model; X-rays; radioactivity; nuclear binding energy",
            "E=hf; KEmax=hf−φ; λ=h/p; En=−13.6Z²/n² eV; N=N0e^(−λt); t½=0.693/λ",
            "This is a scoring chapter because the questions are formula-direct. Learn the graphs of the photoelectric effect."),

        // Chemistry (12)
        ch("C", "Mole Concept", 11, 4, "M", listOf("Basic Algebra"),
            "Stoichiometry; limiting reagent; concentration terms; equivalent concept",
            "n=m/M; Molarity=n/V(L); Molality=n/kg solvent; Mole fraction=n1/Σn; Eq. wt=M/n-factor",
            "Convert everything to moles first. Balance the equation before comparing amounts."),
        ch("C", "Atomic Structure", 11, 5, "M", listOf("Mole Concept"),
            "Bohr model; quantum numbers; orbitals; electronic configuration; de Broglie",
            "rn=0.529n²/Z Å; En=−13.6Z²/n² eV; λ=h/mv; Δx·Δp≥h/4π; nodes=n−l−1 radial",
            "Follow Aufbau, Pauli and Hund together. Cr and Cu are the usual exceptions."),
        ch("C", "Periodic Table", 11, 4, "L", listOf("Atomic Structure"),
            "Periodic trends; ionization energy; electron affinity; electronegativity",
            "Effective nuclear charge Zeff=Z−S; atomic radius falls across a period and rises down a group",
            "Exceptions in IE (N>O, Be>B) are asked often. Learn the reason for each."),
        ch("C", "Chemical Bonding", 11, 7, "H", listOf("Periodic Table"),
            "VSEPR; hybridization; MOT; dipole moment; hydrogen bonding",
            "Bond order=(Nb−Na)/2; Formal charge=V−N−B/2; sp=180°, sp²=120°, sp³=109.5°",
            "Count lone pairs to find shape. For MOT, O2 is paramagnetic and N2 is diamagnetic."),
        ch("C", "Chemical Thermodynamics", 11, 5, "M", listOf("Mole Concept", "Thermodynamics & KTG"),
            "Enthalpy; Hess law; entropy; Gibbs energy; spontaneity",
            "ΔH=ΔU+ΔngRT; ΔG=ΔH−TΔS; ΔG°=−RTlnK; Hess: ΔHrxn=ΣΔHf(p)−ΣΔHf(r)",
            "A process is spontaneous when ΔG<0. Check the sign of both ΔH and ΔS."),
        ch("C", "Chemical Equilibrium", 11, 8, "H", listOf("Chemical Thermodynamics", "Quadratic Equations & Complex Numbers"),
            "Kc, Kp; Le Chatelier; pH; buffers; solubility product; hydrolysis",
            "Kp=Kc(RT)^Δng; pH=−log[H+]; pH=pKa+log([A−]/[HA]); Ksp=[A]^x[B]^y; Kw=10⁻¹⁴",
            "Build an ICE table for every equilibrium. Ionic equilibrium is a high-scoring part of this chapter."),
        ch("C", "Electrochemistry", 12, 5, "M", listOf("Chemical Equilibrium"),
            "Nernst equation; Galvanic cells; conductance; Kohlrausch law; Faraday laws",
            "E=E°−(0.059/n)logQ; ΔG=−nFE; w=ZIt; Λm=κ×1000/M; F=96500 C",
            "Oxidation takes place at the anode in every kind of cell."),
        ch("C", "Chemical Kinetics", 12, 4, "M", listOf("Mole Concept", "Differential Equations"),
            "Rate law; order; Arrhenius; half-life; integrated rate equations",
            "Rate=k[A]^n; t½=0.693/k (first order); k=Ae^(−Ea/RT); ln(k2/k1)=Ea/R(1/T1−1/T2)",
            "Order is found only by experiment, not from the balanced equation."),
        ch("C", "General Organic Chemistry", 11, 8, "H", listOf("Chemical Bonding"),
            "Inductive, resonance, hyperconjugation; acidity and basicity; carbocation stability; isomerism",
            "Stability: 3°>2°>1° carbocation; +I and +M groups raise basicity; −I and −M groups raise acidity",
            "Decide stability by resonance first, then by inductive effect. GOC is the base of the whole organic section."),
        ch("C", "Organic Reactions", 12, 12, "H", listOf("General Organic Chemistry"),
            "Haloalkanes; alcohols and phenols; aldehydes and ketones; carboxylic acids; amines; named reactions",
            "SN1 (3°), SN2 (1°); Aldol, Cannizzaro; Hoffmann bromamide; Sandmeyer; Wolff–Kishner; Clemmensen",
            "Make a named-reaction page. Practice converting one compound to another in 3 to 4 steps."),
        ch("C", "Coordination Compounds", 12, 6, "H", listOf("Chemical Bonding"),
            "Werner theory; CFT; isomerism; IUPAC naming; magnetic moment",
            "μ=√n(n+2) BM; CFSE for d-orbitals; EAN=Z−ox.state+2×CN",
            "Learn the spectrochemical series. Weak field gives high spin."),
        ch("C", "Inorganic: p, d & f Block", 12, 8, "M", listOf("Periodic Table", "Chemical Bonding"),
            "Group trends; oxides and oxoacids; KMnO4 and K2Cr2O7; lanthanoid contraction; metallurgy",
            "Acidity of oxides rises across a period; inert pair effect in group 13 to 15",
            "Inorganic is mostly NCERT. Reading it fully two times is better than any other trick."),

        // Maths (14)
        ch("M", "Trigonometry", 11, 5, "M", listOf("Basic Algebra"),
            "Identities; equations; inverse trig functions; heights and distances",
            "sin²θ+cos²θ=1; sin(A±B)=sinAcosB±cosAsinB; sinC+sinD=2sin((C+D)/2)cos((C−D)/2); a/sinA=2R",
            "Inverse trig needs the right principal value range. Practice both identities and graphs."),
        ch("M", "Quadratic Equations & Complex Numbers", 11, 7, "H", listOf("Trigonometry"),
            "Nature of roots; Argand plane; roots of unity; De Moivre",
            "D=b²−4ac; x=(−b±√D)/2a; α+β=−b/a; αβ=c/a; |z|²=zz̄; e^(iθ)=cosθ+isinθ",
            "Use the geometric meaning of complex numbers on the Argand plane for locus questions."),
        ch("M", "Sequences & Series", 11, 5, "M", listOf("Quadratic Equations & Complex Numbers"),
            "AP; GP; HP; AM–GM inequality; special sums",
            "Tn=a+(n−1)d; Sn=n/2[2a+(n−1)d]; Sn(GP)=a(rⁿ−1)/(r−1); S∞=a/(1−r); AM≥GM≥HM",
            "Use AM–GM for max and min problems."),
        ch("M", "Permutations, Combinations & Binomial", 11, 6, "H", listOf("Sequences & Series"),
            "Arrangements; distributions; binomial theorem; general term",
            "nPr=n!/(n−r)!; nCr=n!/(r!(n−r)!); Tr+1=nCr·x^(n−r)·a^r; (1+x)ⁿ=ΣnCr·xʳ",
            "Decide whether order matters. Count the complement if direct counting is long."),
        ch("M", "Matrices & Determinants", 12, 6, "M", listOf("Permutations, Combinations & Binomial"),
            "Matrix algebra; inverse; system of linear equations; properties of determinants",
            "A⁻¹=adj(A)/|A|; |adj A|=|A|^(n−1); |AB|=|A||B|; Cramer's rule",
            "Unique solution if |A|≠0. Use row operations to simplify determinants before expanding."),
        ch("M", "Straight Lines & Circles", 11, 8, "H", listOf("Trigonometry", "Quadratic Equations & Complex Numbers"),
            "Slope forms; distance from point to line; tangent and normal; radical axis; family of circles",
            "y−y1=m(x−x1); d=|ax1+by1+c|/√(a²+b²); (x−h)²+(y−k)²=r²; T=0 tangent",
            "Use a family of lines or circles through an intersection: S+λL=0."),
        ch("M", "Conic Sections", 11, 7, "H", listOf("Straight Lines & Circles"),
            "Parabola; ellipse; hyperbola; tangents; normals; eccentricity",
            "y²=4ax; x²/a²+y²/b²=1; x²/a²−y²/b²=1; e²=1−b²/a² (ellipse); e²=1+b²/a² (hyperbola)",
            "Parametric form makes tangent and normal problems much shorter."),
        ch("M", "Limits, Continuity & Derivatives", 11, 6, "H", listOf("Trigonometry", "Quadratic Equations & Complex Numbers"),
            "Standard limits; L'Hospital; differentiability; chain rule; implicit and parametric differentiation",
            "lim sinx/x=1; lim(1+x)^(1/x)=e; d(uv)=u'v+uv'; d(u/v)=(u'v−uv')/v²",
            "A continuous function need not be differentiable. Check left and right limits at sharp points."),
        ch("M", "Application of Derivatives", 12, 6, "H", listOf("Limits, Continuity & Derivatives"),
            "Maxima and minima; monotonicity; tangent and normal; Rolle and LMVT",
            "f'(x)=0 gives critical points; f''(x)<0 is a maximum; slope of tangent=dy/dx",
            "Use the second derivative test, and always check the domain endpoints."),
        ch("M", "Integration", 12, 10, "H", listOf("Application of Derivatives"),
            "Substitution; by parts; partial fractions; definite integral properties; area under curves",
            "∫xⁿdx=xⁿ⁺¹/(n+1); ∫u dv=uv−∫v du; ∫ₐᵇf(x)dx=∫ₐᵇf(a+b−x)dx; ∫₀^{2a}f=2∫₀^a f if f(2a−x)=f(x)",
            "Learn all the definite integral properties. They save a lot of time in Advanced."),
        ch("M", "Differential Equations", 12, 4, "M", listOf("Integration"),
            "Variable separable; homogeneous; linear first-order",
            "dy/dx+Py=Q gives IF=e^(∫P dx); solution y·IF=∫Q·IF dx",
            "Identify the type first, then apply its fixed method."),
        ch("M", "Vectors & 3D", 12, 8, "H", listOf("Trigonometry", "Matrices & Determinants"),
            "Dot and cross product; scalar triple product; lines and planes in 3D; shortest distance",
            "a·b=|a||b|cosθ; |a×b|=|a||b|sinθ; [a b c]=a·(b×c); distance of point from plane=|ax1+by1+cz1+d|/√(a²+b²+c²)",
            "Convert geometry to vectors and use triple products for volume and coplanarity."),
        ch("M", "Probability", 12, 6, "M", listOf("Permutations, Combinations & Binomial"),
            "Conditional probability; Bayes theorem; binomial distribution; random variable",
            "P(A|B)=P(A∩B)/P(B); P(A)=ΣP(A|Ei)P(Ei); P(X=r)=nCr·p^r·q^(n−r)",
            "Draw a tree diagram for Bayes problems."),
        ch("M", "Basic Algebra", 9, 0, "L", emptyList(),
            "Class 9–10 foundation: exponents, factorisation, linear equations, coordinate geometry",
            "(a+b)²=a²+2ab+b²; a²−b²=(a−b)(a+b); logarithm laws",
            "Everything in this list starts from here. Spend a weekend on it if you are weak.")
    )

    val byTitle: Map<String, Chapter> = allChapters.associateBy { it.title }

    /**
     * Resolves the ordered prerequisite chain ending with [goalTitle].
     * Uses DFS post-order traversal with cycle protection so every foundation chapter appears
     * before any chapter that depends on it.
     */
    fun getBacklogPath(goalTitle: String): List<Chapter> {
        val result = mutableListOf<Chapter>()
        val visited = mutableSetOf<String>()
        val inStack = mutableSetOf<String>()

        fun visit(title: String) {
            if (title in visited || title in inStack) return
            val chapter = byTitle[title] ?: return
            inStack.add(title)
            for (prereq in chapter.prerequisites) {
                visit(prereq)
            }
            inStack.remove(title)
            visited.add(title)
            result.add(chapter)
        }

        visit(goalTitle)
        return result
    }

    /**
     * Returns chapters that directly depend on [chapterTitle] (what it unlocks).
     */
    fun getUnlockedBy(chapterTitle: String): List<Chapter> {
        return allChapters.filter { chapterTitle in it.prerequisites }
    }
}
